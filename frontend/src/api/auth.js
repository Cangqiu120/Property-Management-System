import request from '@/utils/request'

// 第一步登录：验证用户名密码，获取角色列表
export const loginStep1 = (data) => {
  return request({
    url: '/auth/login/step1',
    method: 'post',
    data
  })
}

// 第二步登录：选择角色后完成登录，获取Token
export const loginStep2 = (data) => {
  return request({
    url: '/auth/login/step2',
    method: 'post',
    data
  })
}


export const getUserInfo = () => {
  return request({
    url: '/auth/info',
    method: 'get'
  })
}

export const logout = () => {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}
