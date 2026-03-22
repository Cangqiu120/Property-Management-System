import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { loginStep1, loginStep2, getUserInfo, logout as logoutApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  // 临时存储登录信息，用于第二步登录
  const tempCredentials = ref(null)
  // 存储角色列表
  const roleList = ref([])

  const isLoggedIn = computed(() => !!token.value)

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const clearToken = () => {
    token.value = ''
    userInfo.value = null
    tempCredentials.value = null
    roleList.value = []
    localStorage.removeItem('token')
  }

  // 第一步登录：获取角色列表
  const loginStepOne = async (credentials) => {
    const res = await loginStep1(credentials)
    tempCredentials.value = credentials
    roleList.value = res.data.roles
    return res
  }

  // 第二步登录：选择角色后完成登录
  const loginStepTwo = async (role) => {
    const credentials = {
      ...tempCredentials.value,
      role: role
    }
    const res = await loginStep2(credentials)
    setToken(res.data.token)
    await fetchUserInfo()
    // 清理临时数据
    tempCredentials.value = null
    roleList.value = []
    return res
  }

  const fetchUserInfo = async () => {
    const res = await getUserInfo()
    console.log('===== 获取用户信息 =====')
    console.log('完整响应:', res)
    console.log('用户数据:', res.data)
    console.log('所有字段:', Object.keys(res.data))
    console.log('role 字段:', res.data.role)
    console.log('roles 字段:', res.data.roles)
    userInfo.value = res.data
    return res
  }

  const logout = async () => {
    try {
      // 调用后端注销接口，清除Redis中的登录状态
      await logoutApi()
    } catch (error) {
      console.error('注销请求失败:', error)
    }
    clearToken()
  }

  return {
    token,
    userInfo,
    roleList,
    isLoggedIn,
    loginStepOne,
    loginStepTwo,
    logout,
    fetchUserInfo
  }
})
