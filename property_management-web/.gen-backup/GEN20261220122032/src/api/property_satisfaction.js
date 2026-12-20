import request, { toPageData } from '@/utils/request'

// 满意度调查接口：property_satisfaction（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertySatisfactionList(params) {
  return request({
    url: '/api/demo/property_satisfaction/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertySatisfaction(params) {
  return request({
    url: '/api/demo/property_satisfaction/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertySatisfactionDetail(id) {
  return request({
    url: `/api/demo/property_satisfaction/${id}`,
    method: 'get'
  })
}
export function createPropertySatisfaction(data) {
  return request({
    url: '/api/demo/property_satisfaction',
    method: 'post',
    data
  })
}
export function updatePropertySatisfaction(id, data) {
  return request({
    url: '/api/demo/property_satisfaction',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertySatisfaction(id) {
  return request({
    url: `/api/demo/property_satisfaction/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
