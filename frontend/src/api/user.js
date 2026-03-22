import request from '@/utils/request'

// 获取用户分页列表
export const getUserPage = (params) => {
  return request({
    url: '/users',
    method: 'get',
    params
  })
}

// 新增用户
export const addUser = (data) => {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

// 更新用户
export const updateUser = (data) => {
  return request({
    url: '/users',
    method: 'put',
    data
  })
}

// 删除用户
export const deleteUser = (id) => {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}
