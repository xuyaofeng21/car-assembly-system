import request from './request'

// 手动分配资源
export const allocateResources = (data) => {
  return request({
    url: '/resource-allocation/allocate',
    method: 'post',
    data
  })
}

// 自动分配资源（单个任务）
export const autoAllocateTask = (taskId) => {
  return request({
    url: `/resource-allocation/auto-allocate/${taskId}`,
    method: 'post'
  })
}

// 批量自动分配资源
export const autoAllocateTasks = (orderId) => {
  return request({
    url: '/resource-allocation/auto-allocate-batch',
    method: 'post',
    params: { orderId }
  })
}

// 获取可用资源列表
export const getAvailableResources = (taskId) => {
  return request({
    url: `/resource-allocation/available-resources/${taskId}`,
    method: 'get'
  })
}

// 释放资源
export const releaseResources = (taskId) => {
  return request({
    url: `/resource-allocation/release/${taskId}`,
    method: 'post'
  })
}
