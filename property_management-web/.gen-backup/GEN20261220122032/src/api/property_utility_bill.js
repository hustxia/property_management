import request, { toPageData } from '@/utils/request'

// 代收账单接口：property_utility_bill（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyUtilityBillList(params) {
  return request({
    url: '/api/demo/property_utility_bill/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyUtilityBill(params) {
  return request({
    url: '/api/demo/property_utility_bill/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyUtilityBillDetail(id) {
  return request({
    url: `/api/demo/property_utility_bill/${id}`,
    method: 'get'
  })
}
export function createPropertyUtilityBill(data) {
  return request({
    url: '/api/demo/property_utility_bill',
    method: 'post',
    data
  })
}
export function updatePropertyUtilityBill(id, data) {
  return request({
    url: '/api/demo/property_utility_bill',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyUtilityBill(id) {
  return request({
    url: `/api/demo/property_utility_bill/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
