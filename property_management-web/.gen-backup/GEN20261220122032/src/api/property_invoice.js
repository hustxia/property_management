import request, { toPageData } from '@/utils/request'

// 发票管理接口：property_invoice（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyInvoiceList(params) {
  return request({
    url: '/api/demo/property_invoice/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyInvoice(params) {
  return request({
    url: '/api/demo/property_invoice/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyInvoiceDetail(id) {
  return request({
    url: `/api/demo/property_invoice/${id}`,
    method: 'get'
  })
}
export function createPropertyInvoice(data) {
  return request({
    url: '/api/demo/property_invoice',
    method: 'post',
    data
  })
}
export function updatePropertyInvoice(id, data) {
  return request({
    url: '/api/demo/property_invoice',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyInvoice(id) {
  return request({
    url: `/api/demo/property_invoice/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
