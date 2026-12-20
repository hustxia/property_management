import request, { toPageData } from '@/utils/request'

// 供应商接口：property_supplier（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertySupplierList(params) {
  return request({
    url: '/api/demo/property_supplier/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertySupplier(params) {
  return request({
    url: '/api/demo/property_supplier/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertySupplierDetail(id) {
  return request({
    url: `/api/demo/property_supplier/${id}`,
    method: 'get'
  })
}
export function createPropertySupplier(data) {
  return request({
    url: '/api/demo/property_supplier',
    method: 'post',
    data
  })
}
export function updatePropertySupplier(id, data) {
  return request({
    url: '/api/demo/property_supplier',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertySupplier(id) {
  return request({
    url: `/api/demo/property_supplier/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
