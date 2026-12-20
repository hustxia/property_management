import request, { toPageData } from '@/utils/request'

// 物资分类接口：property_material_category（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyMaterialCategoryList(params) {
  return request({
    url: '/api/demo/property_material_category/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyMaterialCategory(params) {
  return request({
    url: '/api/demo/property_material_category/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyMaterialCategoryDetail(id) {
  return request({
    url: `/api/demo/property_material_category/${id}`,
    method: 'get'
  })
}
export function createPropertyMaterialCategory(data) {
  return request({
    url: '/api/demo/property_material_category',
    method: 'post',
    data
  })
}
export function updatePropertyMaterialCategory(id, data) {
  return request({
    url: '/api/demo/property_material_category',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyMaterialCategory(id) {
  return request({
    url: `/api/demo/property_material_category/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
