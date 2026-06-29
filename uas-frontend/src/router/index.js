import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    name: 'UserList',
    component: () => import('../views/UserList.vue'),
    meta: { requiresAuth: true, roles: ['admin'] }
  },
  {
    path: '/apps',
    name: 'AppList',
    component: () => import('../views/AppList.vue'),
    meta: { requiresAuth: true, roles: ['admin'] }
  },
  {
    path: '/login-logs',
    name: 'LoginLogList',
    component: () => import('../views/LogList.vue'),
    meta: { requiresAuth: true, roles: ['admin'] }
  },
  {
    path: '/operation-logs',
    name: 'OperationLogList',
    component: () => import('../views/OperationLogList.vue'),
    meta: { requiresAuth: true, roles: ['admin'] }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由守卫：检查登录状态和角色
router.beforeEach((to, from, next) => {
  // 登录页无需校验
  if (to.path === '/login') {
    next()
    return
  }

  const token = localStorage.getItem('token')
  const userType = localStorage.getItem('userType')

  // 未登录，跳转到登录页
  if (!token) {
    next(`/login?redirect=${to.path}`)
    return
  }

  // 已登录但访问需要 admin 角色的页面，且当前用户不是管理员
  if (to.meta.roles && to.meta.roles.includes('admin') && userType !== '0') {
    // 普通用户，重定向到首页并提示
    next('/login')
    return
  }

  next()
})

export default router
