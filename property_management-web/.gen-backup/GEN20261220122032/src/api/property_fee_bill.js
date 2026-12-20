import request, { toPageData } from '@/utils/request'

// 物业费账单接口：property_fee_bill（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyFeeBillList(params) {
  return request({
    url: '/api/demo/property_fee_bill/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyFeeBill(params) {
  return request({
    url: '/api/demo/property_fee_bill/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyFeeBillDetail(id) {
  return request({
    url: `/api/demo/property_fee_bill/${id}`,
    method: 'get'
  })
}
export function createPropertyFeeBill(data) {
  return request({
    url: '/api/demo/property_fee_bill',
    method: 'post',
    data
  })
}
export function updatePropertyFeeBill(id, data) {
  return request({
    url: '/api/demo/property_fee_bill',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyFeeBill(id) {
  return request({
    url: `/api/demo/property_fee_bill/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
