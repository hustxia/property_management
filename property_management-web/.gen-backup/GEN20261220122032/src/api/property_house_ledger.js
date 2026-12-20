import request, { toPageData } from '@/utils/request'

// 房屋台账接口：property_house_ledger（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyHouseLedgerList(params) {
  return request({
    url: '/api/demo/property_house_ledger/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyHouseLedger(params) {
  return request({
    url: '/api/demo/property_house_ledger/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyHouseLedgerDetail(id) {
  return request({
    url: `/api/demo/property_house_ledger/${id}`,
    method: 'get'
  })
}
export function createPropertyHouseLedger(data) {
  return request({
    url: '/api/demo/property_house_ledger',
    method: 'post',
    data
  })
}
export function updatePropertyHouseLedger(id, data) {
  return request({
    url: '/api/demo/property_house_ledger',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyHouseLedger(id) {
  return request({
    url: `/api/demo/property_house_ledger/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
