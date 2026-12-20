import request, { toPageData } from '@/utils/request'

// 装修押金接口：property_decoration_deposit（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyDecorationDepositList(params) {
  return request({
    url: '/api/demo/property_decoration_deposit/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyDecorationDeposit(params) {
  return request({
    url: '/api/demo/property_decoration_deposit/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyDecorationDepositDetail(id) {
  return request({
    url: `/api/demo/property_decoration_deposit/${id}`,
    method: 'get'
  })
}
export function createPropertyDecorationDeposit(data) {
  return request({
    url: '/api/demo/property_decoration_deposit',
    method: 'post',
    data
  })
}
export function updatePropertyDecorationDeposit(id, data) {
  return request({
    url: '/api/demo/property_decoration_deposit',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyDecorationDeposit(id) {
  return request({
    url: `/api/demo/property_decoration_deposit/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
