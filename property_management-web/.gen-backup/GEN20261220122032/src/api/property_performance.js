import request, { toPageData } from '@/utils/request'

// 绩效指标接口：property_performance（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyPerformanceList(params) {
  return request({
    url: '/api/demo/property_performance/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyPerformance(params) {
  return request({
    url: '/api/demo/property_performance/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyPerformanceDetail(id) {
  return request({
    url: `/api/demo/property_performance/${id}`,
    method: 'get'
  })
}
export function createPropertyPerformance(data) {
  return request({
    url: '/api/demo/property_performance',
    method: 'post',
    data
  })
}
export function updatePropertyPerformance(id, data) {
  return request({
    url: '/api/demo/property_performance',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyPerformance(id) {
  return request({
    url: `/api/demo/property_performance/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
