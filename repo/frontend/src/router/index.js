import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册', guest: true }
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'schedule',
        name: 'Schedule',
        component: () => import('../views/ReservationSchedule.vue'),
        meta: { title: '预约表格' }
      },
      {
        path: 'my-reservations',
        name: 'MyReservations',
        component: () => import('../views/MyReservations.vue'),
        meta: { title: '我的预约' }
      },
      {
        path: 'resources',
        name: 'Resources',
        component: () => import('../views/ResourceManagement.vue'),
        meta: { title: '资源管理', admin: true }
      },
      {
        path: 'reservations',
        name: 'Reservations',
        component: () => import('../views/ReservationManagement.vue'),
        meta: { title: '预约管理', admin: true }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/UserManagement.vue'),
        meta: { title: '用户管理', admin: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 资源预约管理系统` : '资源预约管理系统'
  
  const token = getToken()
  
  // 访问游客页面
  if (to.meta.guest) {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }
  
  // 需要登录的页面
  if (!token) {
    next('/login')
    return
  }
  
  next()
})

export default router
