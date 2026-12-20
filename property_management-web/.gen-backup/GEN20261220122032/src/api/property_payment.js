import request, { toPageData } from '@/utils/request'

// 收款记录接口：property_payment（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyPaymentList(params) {
  return request({
    url: '/api/demo/property_payment/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyPayment(params) {
  return request({
    url: '/api/demo/property_payment/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyPaymentDetail(id) {
  return request({
    url: `/api/demo/property_payment/${id}`,
    method: 'get'
  })
}
export function createPropertyPayment(data) {
  return request({
    url: '/api/demo/property_payment',
    method: 'post',
    data
  })
}
export function updatePropertyPayment(id, data) {
  return request({
    url: '/api/demo/property_payment',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyPayment(id) {
  return request({
    url: `/api/demo/property_payment/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
