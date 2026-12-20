import request, { toPageData } from '@/utils/request'

// 物资库存接口：property_material_stock（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyMaterialStockList(params) {
  return request({
    url: '/api/demo/property_material_stock/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyMaterialStock(params) {
  return request({
    url: '/api/demo/property_material_stock/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyMaterialStockDetail(id) {
  return request({
    url: `/api/demo/property_material_stock/${id}`,
    method: 'get'
  })
}
export function createPropertyMaterialStock(data) {
  return request({
    url: '/api/demo/property_material_stock',
    method: 'post',
    data
  })
}
export function updatePropertyMaterialStock(id, data) {
  return request({
    url: '/api/demo/property_material_stock',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyMaterialStock(id) {
  return request({
    url: `/api/demo/property_material_stock/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
