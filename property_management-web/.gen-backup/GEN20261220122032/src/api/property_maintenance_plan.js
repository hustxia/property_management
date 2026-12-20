import request, { toPageData } from '@/utils/request'

// 维保计划接口：property_maintenance_plan（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyMaintenancePlanList(params) {
  return request({
    url: '/api/demo/property_maintenance_plan/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyMaintenancePlan(params) {
  return request({
    url: '/api/demo/property_maintenance_plan/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyMaintenancePlanDetail(id) {
  return request({
    url: `/api/demo/property_maintenance_plan/${id}`,
    method: 'get'
  })
}
export function createPropertyMaintenancePlan(data) {
  return request({
    url: '/api/demo/property_maintenance_plan',
    method: 'post',
    data
  })
}
export function updatePropertyMaintenancePlan(id, data) {
  return request({
    url: '/api/demo/property_maintenance_plan',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyMaintenancePlan(id) {
  return request({
    url: `/api/demo/property_maintenance_plan/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
