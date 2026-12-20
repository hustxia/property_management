import request, { toPageData } from '@/utils/request'

// 设备台账接口：property_equipment（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyEquipmentList(params) {
  return request({
    url: '/api/demo/property_equipment/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyEquipment(params) {
  return request({
    url: '/api/demo/property_equipment/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyEquipmentDetail(id) {
  return request({
    url: `/api/demo/property_equipment/${id}`,
    method: 'get'
  })
}
export function createPropertyEquipment(data) {
  return request({
    url: '/api/demo/property_equipment',
    method: 'post',
    data
  })
}
export function updatePropertyEquipment(id, data) {
  return request({
    url: '/api/demo/property_equipment',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyEquipment(id) {
  return request({
    url: `/api/demo/property_equipment/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
