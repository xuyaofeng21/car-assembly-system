import request from './request'

// 员工列表
export const getEmployeeList = () => {
  return request({
    url: '/employees',
    method: 'get'
  })
}

// 新增员工
export const createEmployee = (data) => {
  return request({
    url: '/employees',
    method: 'post',
    data
  })
}

// 更新员工
export const updateEmployee = (employeeId, data) => {
  return request({
    url: `/employees/${employeeId}`,
    method: 'put',
    data
  })
}

// 删除员工
export const deleteEmployee = (employeeId) => {
  return request({
    url: `/employees/${employeeId}`,
    method: 'delete'
  })
}

// 设备列表
export const getDeviceList = () => {
  return request({
    url: '/devices',
    method: 'get'
  })
}

// 新增设备
export const createDevice = (data) => {
  return request({
    url: '/devices',
    method: 'post',
    data
  })
}

// 更新设备
export const updateDevice = (deviceId, data) => {
  return request({
    url: `/devices/${deviceId}`,
    method: 'put',
    data
  })
}

// 删除设备
export const deleteDevice = (deviceId) => {
  return request({
    url: `/devices/${deviceId}`,
    method: 'delete'
  })
}

// 排班列表
export const getWorkScheduleList = () => {
  return request({
    url: '/work-schedules',
    method: 'get'
  })
}

// 新增排班
export const createWorkSchedule = (data) => {
  return request({
    url: '/work-schedules',
    method: 'post',
    data
  })
}

// 更新排班
export const updateWorkSchedule = (scheduleId, data) => {
  return request({
    url: `/work-schedules/${scheduleId}`,
    method: 'put',
    data
  })
}

// 删除排班
export const deleteWorkSchedule = (scheduleId) => {
  return request({
    url: `/work-schedules/${scheduleId}`,
    method: 'delete'
  })
}

// 工位列表
export const getStationList = () => {
  return request({
    url: '/stations',
    method: 'get'
  })
}
