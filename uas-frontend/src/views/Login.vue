<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/auth'
import request from '../utils/request'

const router = useRouter()
const route = useRoute()

const loginType = ref('password')

const form = reactive({
  username: '',
  password: '',
  phone: '',
  smsCode: '',
  corpName: '',
  corpCode: '',
  corpPassword: ''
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
  console.log('handleOAuthRedirect 被调用, redirect:', redirect)
  const params = parseRedirectQuery(redirect)
  console.log('parseRedirectQuery 结果:', params)
  if (!params || !params.appKey || !params.redirectUri) {
    // 不是 OAuth 重定向，走普通路由跳转
    console.log('OAuth 参数不完整，跳转到后台')
    router.push('/')
    return
  }
  try {
    // 调用后端 API 完成授权，获取最终的重定向 URL
    console.log('开始调用 /oauth/authorize/json')
    const res = await request({
      url: '/oauth/authorize/json',
      method: 'get',
      params: {
        appKey: params.appKey,
        redirectUri: params.redirectUri,
        state: params.state || undefined
      }
    })
    console.log('/oauth/authorize/json 返回:', res)
    if (res.code === 200 && res.data.redirectUrl) {
      // 跳转到第三方应用的回调地址（携带 code 和 state）
      console.log('跳转到游戏:', res.data.redirectUrl)
      window.location.href = res.data.redirectUrl
    } else {
      ElMessage.error('OAuth 授权失败')
      console.log('OAuth 授权失败')
      router.push('/')
    }
  } catch (error) {
    console.error('OAuth 请求失败:', error)
    ElMessage.error('OAuth 授权请求失败')
    router.push('/')
  }
}

async function handleLogin() {
  if (loginType.value === 'password') {
    if (!form.username || !form.password) {
      ElMessage.warning('请输入用户名和密码')
      return
    }
  } else if (loginType.value === 'sms') {
    if (!form.phone || !form.smsCode) {
      ElMessage.warning('请输入手机号和验证码')
      return
    }
    ElMessage.info('短信登录功能开发中')
    return
  } else if (loginType.value === 'corp') {
    if (!form.corpName || !form.corpCode || !form.corpPassword) {
      ElMessage.warning('请填写完整企业信息')
      return
    }
    ElMessage.info('企业登录功能开发中')
    return
  }

  loading.value = true
  try {
    const res = await login({
      username: form.username,
      password: form.password
    })

    const { token, userType, username, nickname } = res.data

    localStorage.removeItem('token')
    localStorage.removeItem('userType')
    localStorage.removeItem('username')
    localStorage.removeItem('nickname')

    localStorage.setItem('token', token)
    localStorage.setItem('userType', userType)
    localStorage.setItem('username', username)
    localStorage.setItem('nickname', nickname)

    ElMessage.success(`欢迎回来，${nickname || username}`)

    // 检查是否来自 OAuth 授权流程
    // 尝试从 route.query 获取 redirect
    let redirect = route.query.redirect
    console.log('route.query.redirect:', redirect)
    console.log('window.location.hash:', window.location.hash)
    
    // 如果 route.query.redirect 为空，尝试从 hash 中解析
    if (!redirect) {
      const hash = window.location.hash
      const hashIndex = hash.indexOf('?')
      if (hashIndex !== -1) {
        const hashParams = new URLSearchParams(hash.substring(hashIndex + 1))
        redirect = hashParams.get('redirect')
        console.log('从 hash 解析的 redirect:', redirect)
      }
    }
    
    if (redirect && redirect.includes('/oauth/authorize')) {
      // 从游戏界面过来的，走 OAuth 流程返回游戏
      await handleOAuthRedirect(redirect)
    } else {
      // 直接访问 UAS 登录页，跳转到后台管理
      console.log('不是 OAuth 流程，跳转到后台')
      router.push('/')
    }
  } catch (error) {
    // 错误已在 request.js 中处理
  } finally {
    loading.value = false
  }
}

function getSmsCode() {
  if (!form.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  ElMessage.info('验证码发送功能开发中')
}
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="login-title">UAS 统一认证</h1>
      <p class="login-subtitle">请登录以继续</p>

      <div class="login-tabs">
        <div
          :class="['login-tab', { active: loginType === 'password' }]"
          @click="loginType = 'password'"
        >
          账号密码登录
        </div>
        <div
          :class="['login-tab', { active: loginType === 'sms' }]"
          @click="loginType = 'sms'"
        >
          短信验证码登录
        </div>
        <div
          :class="['login-tab', { active: loginType === 'corp' }]"
          @click="loginType = 'corp'"
        >
          企业登录
        </div>
      </div>

      <el-form :model="form" label-width="0">
        <template v-if="loginType === 'password'">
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
        </template>

        <template v-else-if="loginType === 'sms'">
          <el-form-item>
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号"
              size="large"
              :prefix-icon="'Mobile'"
            />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.smsCode"
              placeholder="请输入验证码"
              size="large"
              :prefix-icon="'Message'"
              @keyup.enter="handleLogin"
            >
              <template #append>
                <el-button @click="getSmsCode">获取验证码</el-button>
              </template>
            </el-input>
          </el-form-item>
        </template>

        <template v-else-if="loginType === 'corp'">
          <el-form-item>
            <el-input
              v-model="form.corpName"
              placeholder="请输入企业名称"
              size="large"
              :prefix-icon="'Building'"
            />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.corpCode"
              placeholder="请输入统一社会信用代码"
              size="large"
              :prefix-icon="'CreditCard'"
            />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.corpPassword"
              type="password"
              placeholder="请输入企业密码"
              size="large"
              show-password
              :prefix-icon="'Lock'"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
        </template>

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
  width: 420px;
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
  margin: 0 0 24px 0;
  font-size: 14px;
  color: #909399;
}

.login-tabs {
  display: flex;
  margin-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.login-tab {
  flex: 1;
  padding: 12px 0;
  text-align: center;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.login-tab:hover {
  color: #409eff;
}

.login-tab.active {
  color: #409eff;
  font-weight: 500;
}

.login-tab.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 2px;
  background: #409eff;
}
</style>
