import request from './request'

// 获取字典
export const getDictByType = (type) => {
  return request({
    url: `/dict/${type}`,
    method: 'get'
  })
}
