import request from './request'

// 获取订单列表
export const getOrderList = (params) => {
  return request({
    url: '/orders',
    method: 'get',
    params
  })
}

// 创建订单
export const createOrder = (data) => {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

// 获取订单详情
export const getOrderDetail = (orderId) => {
  return request({
    url: `/orders/${orderId}`,
    method: 'get'
  })
}

// 审核订单
export const approveOrder = (orderId) => {
  return request({
    url: `/orders/${orderId}/approve`,
    method: 'put'
  })
}

// 驳回订单
export const rejectOrder = (orderId, reason) => {
  return request({
    url: `/orders/${orderId}/reject`,
    method: 'put',
    data: { reason }
  })
}

// 取消订单
export const cancelOrder = (orderId, reason) => {
  return request({
    url: `/orders/${orderId}/cancel`,
    method: 'put',
    data: { reason }
  })
}

// 开始生产
export const startProduction = (orderId) => {
  return request({
    url: `/orders/${orderId}/start`,
    method: 'put'
  })
}

// 删除订单
export const deleteOrder = (orderId) => {
  return request({
    url: `/orders/${orderId}`,
    method: 'delete'
  })
}

// 获取订单状态统计
export const getOrderStatusStatistics = () => {
  return request({
    url: '/orders/statistics/status',
    method: 'get'
  })
}
