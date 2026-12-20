import request, { toPageData } from '@/utils/request'

// 设备分类接口：property_equipment_category（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyEquipmentCategoryList(params) {
  return request({
    url: '/api/demo/property_equipment_category/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyEquipmentCategory(params) {
  return request({
    url: '/api/demo/property_equipment_category/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyEquipmentCategoryDetail(id) {
  return request({
    url: `/api/demo/property_equipment_category/${id}`,
    method: 'get'
  })
}
export function createPropertyEquipmentCategory(data) {
  return request({
    url: '/api/demo/property_equipment_category',
    method: 'post',
    data
  })
}
export function updatePropertyEquipmentCategory(id, data) {
  return request({
    url: '/api/demo/property_equipment_category',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyEquipmentCategory(id) {
  return request({
    url: `/api/demo/property_equipment_category/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
