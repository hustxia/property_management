import request, { toPageData } from '@/utils/request'

// 车辆出入接口：property_vehicle_access（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyVehicleAccessList(params) {
  return request({
    url: '/api/demo/property_vehicle_access/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyVehicleAccess(params) {
  return request({
    url: '/api/demo/property_vehicle_access/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyVehicleAccessDetail(id) {
  return request({
    url: `/api/demo/property_vehicle_access/${id}`,
    method: 'get'
  })
}
export function createPropertyVehicleAccess(data) {
  return request({
    url: '/api/demo/property_vehicle_access',
    method: 'post',
    data
  })
}
export function updatePropertyVehicleAccess(id, data) {
  return request({
    url: '/api/demo/property_vehicle_access',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyVehicleAccess(id) {
  return request({
    url: `/api/demo/property_vehicle_access/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
