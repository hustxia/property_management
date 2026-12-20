import request, { toPageData } from '@/utils/request'

// 维保记录接口：property_maintenance_record（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyMaintenanceRecordList(params) {
  return request({
    url: '/api/demo/property_maintenance_record/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyMaintenanceRecord(params) {
  return request({
    url: '/api/demo/property_maintenance_record/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyMaintenanceRecordDetail(id) {
  return request({
    url: `/api/demo/property_maintenance_record/${id}`,
    method: 'get'
  })
}
export function createPropertyMaintenanceRecord(data) {
  return request({
    url: '/api/demo/property_maintenance_record',
    method: 'post',
    data
  })
}
export function updatePropertyMaintenanceRecord(id, data) {
  return request({
    url: '/api/demo/property_maintenance_record',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyMaintenanceRecord(id) {
  return request({
    url: `/api/demo/property_maintenance_record/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
