import request from './request'

// 获取模板列表
export const getTemplateList = (params) => {
  return request({
    url: '/process-templates',
    method: 'get',
    params
  })
}

// 根据车型获取模板列表
export const getTemplatesByCarModel = (carModel) => {
  return request({
    url: `/process-templates/by-car-model/${carModel}`,
    method: 'get'
  })
}

// 创建模板
export const createTemplate = (data) => {
  return request({
    url: '/process-templates',
    method: 'post',
    data
  })
}

// 获取模板详情
export const getTemplateDetail = (templateId) => {
  return request({
    url: `/process-templates/${templateId}`,
    method: 'get'
  })
}

// 更新模板
export const updateTemplate = (templateId, data) => {
  return request({
    url: `/process-templates/${templateId}`,
    method: 'put',
    data
  })
}

// 获取模板的工序列表
export const getTemplateProcesses = (templateId) => {
  return request({
    url: `/process-templates/${templateId}/processes`,
    method: 'get'
  })
}

// 复制模板
export const copyTemplate = (templateId, newVersion) => {
  return request({
    url: `/process-templates/${templateId}/copy`,
    method: 'post',
    params: { newVersion }
  })
}

// 更新模板状态
export const updateTemplateStatus = (templateId, status) => {
  return request({
    url: `/process-templates/${templateId}/status`,
    method: 'put',
    params: { status }
  })
}

// 删除模板
export const deleteTemplate = (templateId) => {
  return request({
    url: `/process-templates/${templateId}`,
    method: 'delete'
  })
}
