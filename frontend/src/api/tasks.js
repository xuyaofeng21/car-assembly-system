import request from './request'

// 获取任务列表
export const getTaskList = (params) => {
  return request({
    url: '/production-tasks',
    method: 'get',
    params
  })
}

// 获取任务详情
export const getTaskDetail = (taskId) => {
  return request({
    url: `/production-tasks/${taskId}`,
    method: 'get'
  })
}

// 开始任务
export const startTask = (taskId) => {
  return request({
    url: `/production-tasks/${taskId}/start`,
    method: 'post'
  })
}

// 完成任务
export const completeTask = (taskId) => {
  return request({
    url: `/production-tasks/${taskId}/complete`,
    method: 'post'
  })
}

// 批量开始任务
export const batchStartTasks = (taskIds) => {
  return request({
    url: '/production-tasks/batch-start',
    method: 'post',
    data: { taskIds }
  })
}
