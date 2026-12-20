import request, { toPageData } from '@/utils/request'

// 客户满意度接口：property_satisfaction_stat（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertySatisfactionStatList(params) {
  return request({
    url: '/api/demo/property_satisfaction_stat/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertySatisfactionStat(params) {
  return request({
    url: '/api/demo/property_satisfaction_stat/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertySatisfactionStatDetail(id) {
  return request({
    url: `/api/demo/property_satisfaction_stat/${id}`,
    method: 'get'
  })
}
export function createPropertySatisfactionStat(data) {
  return request({
    url: '/api/demo/property_satisfaction_stat',
    method: 'post',
    data
  })
}
export function updatePropertySatisfactionStat(id, data) {
  return request({
    url: '/api/demo/property_satisfaction_stat',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertySatisfactionStat(id) {
  return request({
    url: `/api/demo/property_satisfaction_stat/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
