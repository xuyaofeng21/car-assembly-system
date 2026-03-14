import request from './request'

// 获取仪表盘数据
export const getDashboardData = () => {
  return request({
    url: '/dashboard',
    method: 'get'
  })
}

// 获取生产趋势
export const getProductionTrend = (days = 7) => {
  return request({
    url: '/dashboard/production-trend',
    method: 'get',
    params: { days }
  })
}

// 获取工位状态
export const getStationStatus = () => {
  return request({
    url: '/dashboard/station-status',
    method: 'get'
  })
}

// 获取工时统计
export const getWorkTimeStatistics = () => {
  return request({
    url: '/dashboard/worktime-statistics',
    method: 'get'
  })
}

// 获取异常告警
export const getExceptionAlerts = () => {
  return request({
    url: '/dashboard/exception-alerts',
    method: 'get'
  })
}

// 获取生产进度
export const getProductionProgress = () => {
  return request({
    url: '/dashboard/production-progress',
    method: 'get'
  })
}
