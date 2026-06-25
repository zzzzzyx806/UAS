<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/auth'
import request from '../utils/request'

const router = useRouter()
const route = useRoute()

const form = reactive({
  username: '',
  password: ''
})

const loading = ref(false)

/** 解析 redirect 参数中的查询参数 */
function parseRedirectQuery(redirect) {
  if (!redirect) return null
  const queryStart = redirect.indexOf('?')
  if (queryStart === -1) return null
  const searchParams = new URLSearchParams(redirect.substring(queryStart))
  return {
    appKey: searchParams.get('appKey'),
    redirectUri: searchParams.get('redirectUri'),
    state: searchParams.get('state')
  }
}

/** 处理 OAuth2 授权回调 */
async function handleOAuthRedirect(redirect) {
  const params = parseRedirectQuery(redirect)
  if (!params || !params.appKey || !params.redirectUri) {
    // 不是 OAuth 重定向，走普通路由跳转
    router.push(redirect || '/')
    return
  }
  try {
    // 调用后端 API 完成授权，获取最终的重定向 URL
    const res = await request({
      url: '/oauth/authorize/json',
      method: 'get',
      params: {
        appKey: params.appKey,
        redirectUri: params.redirectUri,
        state: params.state || undefined
      }
    })
    if (res.code === 200 && res.data.redirectUrl) {
      // 跳转到第三方应用的回调地址（携带 code 和 state）
      window.location.href = res.data.redirectUrl
    } else {
      ElMessage.error('OAuth 授权失败')
    }
  } catch (error) {
    ElMessage.error('OAuth 授权请求失败')
  }
}

async function handleLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    const res = await login({
      username: form.username,
      password: form.password
    })

    const { token, userType, username, nickname } = res.data

    // 保存登录信息
    localStorage.setItem('token', token)
    localStorage.setItem('userType', userType)
    localStorage.setItem('username', username)
    localStorage.setItem('nickname', nickname)

    ElMessage.success(`欢迎回来，${nickname || username}`)

    // 检查是否有 OAuth2 重定向参数
    const redirect = route.query.redirect
    if (redirect && redirect.includes('/oauth/authorize')) {
      await handleOAuthRedirect(redirect)
      return
    }

    if (userType === 0) {
      // 管理员 -> 跳转到管理后台
      const redirect = route.query.redirect || '/'
      router.push(redirect)
    } else {
      // 普通用户 -> 跳转到 callbackUrl
      const callbackUrl = route.query.callbackUrl
      if (callbackUrl) {
        window.location.href = callbackUrl
      } else {
        // 没有 callbackUrl 时，给普通用户提示
        ElMessage.info('普通用户无需访问管理后台')
      }
    }
  } catch (error) {
    // 错误已在 request.js 中处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="login-title">UAS 统一认证</h1>
      <p class="login-subtitle">请登录以继续</p>

      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            size="large"
            :prefix-icon="'User'"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            :prefix-icon="'Lock'"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            style="width: 100%"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-title {
  text-align: center;
  margin: 0 0 8px 0;
  font-size: 28px;
  color: #303133;
}

.login-subtitle {
  text-align: center;
  margin: 0 0 32px 0;
  font-size: 14px;
  color: #909399;
}
</style>
