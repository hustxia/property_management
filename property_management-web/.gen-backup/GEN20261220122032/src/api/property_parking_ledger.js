import request, { toPageData } from '@/utils/request'

// 车位台账接口：property_parking_ledger（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyParkingLedgerList(params) {
  return request({
    url: '/api/demo/property_parking_ledger/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function getPropertyParkingLedgerOptions(refTable, label, keyword) {
  return request({
    url: '/api/demo/property_parking_ledger/options',
    method: 'get',
    params: { refTable, label, keyword }
  })
}
export function exportPropertyParkingLedger(params) {
  return request({
    url: '/api/demo/property_parking_ledger/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyParkingLedgerDetail(id) {
  return request({
    url: `/api/demo/property_parking_ledger/${id}`,
    method: 'get'
  })
}
export function createPropertyParkingLedger(data) {
  return request({
    url: '/api/demo/property_parking_ledger',
    method: 'post',
    data
  })
}
export function updatePropertyParkingLedger(id, data) {
  return request({
    url: '/api/demo/property_parking_ledger',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyParkingLedger(id) {
  return request({
    url: `/api/demo/property_parking_ledger/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
