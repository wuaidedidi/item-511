import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken, setToken, removeToken } from '../utils/auth'
import { login as loginApi, register as registerApi, getUserInfo } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(null)
  
  // 登录
  async function login(loginForm) {
    const res = await loginApi(loginForm)
    if (res.code === 200) {
      token.value = res.data.token
      setToken(res.data.token)
      userInfo.value = {
        id: res.data.id,
        username: res.data.username,
        realName: res.data.realName,
        role: res.data.role
      }
    }
    return res
  }
  
  // 注册
  async function register(registerForm) {
    return await registerApi(registerForm)
  }
  
  // 获取用户信息
  async function fetchUserInfo() {
    if (!token.value) return null
    try {
      const res = await getUserInfo()
      if (res.code === 200) {
        userInfo.value = res.data
      }
      return res
    } catch (error) {
      logout()
      return null
    }
  }
  
  // 登出
  function logout() {
    token.value = ''
    userInfo.value = null
    removeToken()
  }
  
  // 是否管理员
  function isAdmin() {
    return userInfo.value?.role === 'ADMIN'
  }
  
  return {
    token,
    userInfo,
    login,
    register,
    fetchUserInfo,
    logout,
    isAdmin
  }
})
