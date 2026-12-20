import request, { toPageData } from '@/utils/request'

// 经营看板接口：property_business_dashboard（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyBusinessDashboardList(params) {
  return request({
    url: '/api/demo/property_business_dashboard/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyBusinessDashboard(params) {
  return request({
    url: '/api/demo/property_business_dashboard/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyBusinessDashboardDetail(id) {
  return request({
    url: `/api/demo/property_business_dashboard/${id}`,
    method: 'get'
  })
}
export function createPropertyBusinessDashboard(data) {
  return request({
    url: '/api/demo/property_business_dashboard',
    method: 'post',
    data
  })
}
export function updatePropertyBusinessDashboard(id, data) {
  return request({
    url: '/api/demo/property_business_dashboard',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyBusinessDashboard(id) {
  return request({
    url: `/api/demo/property_business_dashboard/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
