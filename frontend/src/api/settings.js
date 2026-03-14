import request from './request'

export const getSystemConfigs = () => {
  return request({
    url: '/sys-config',
    method: 'get'
  })
}

export const updateSystemConfig = (configId, data) => {
  return request({
    url: `/sys-config/${configId}`,
    method: 'put',
    data
  })
}

export const getAllDictItems = () => {
  return request({
    url: '/dict',
    method: 'get'
  })
}

export const createDictItem = (data) => {
  return request({
    url: '/dict',
    method: 'post',
    data
  })
}

export const updateDictItem = (dictId, data) => {
  return request({
    url: `/dict/${dictId}`,
    method: 'put',
    data
  })
}

export const deleteDictItem = (dictId) => {
  return request({
    url: `/dict/${dictId}`,
    method: 'delete'
  })
}
