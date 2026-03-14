import request from './request'

// 获取资源利用率
export const getResourceUtilization = () => {
  return request({
    url: '/statistics/resource-utilization',
    method: 'get'
  })
}

// 获取预测误差统计
export const getPredictionAccuracy = () => {
  return request({
    url: '/statistics/prediction-accuracy',
    method: 'get'
  })
}

// 获取模型表现指标
export const getPredictionModelStats = () => {
  return request({
    url: '/prediction/stats',
    method: 'get'
  })
}

// 生成预测准确度数据
export const generatePredictionAccuracy = () => {
  return request({
    url: '/statistics/prediction-accuracy/generate',
    method: 'post'
  })
}

// 导出工时统计
export const exportWorktime = () => {
  return request({
    url: '/statistics/export/worktime',
    method: 'get',
    responseType: 'blob'
  })
}
