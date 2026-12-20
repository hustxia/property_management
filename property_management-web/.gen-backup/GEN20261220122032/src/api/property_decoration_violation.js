import request, { toPageData } from '@/utils/request'

// 违规记录接口：property_decoration_violation（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyDecorationViolationList(params) {
  return request({
    url: '/api/demo/property_decoration_violation/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyDecorationViolation(params) {
  return request({
    url: '/api/demo/property_decoration_violation/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyDecorationViolationDetail(id) {
  return request({
    url: `/api/demo/property_decoration_violation/${id}`,
    method: 'get'
  })
}
export function createPropertyDecorationViolation(data) {
  return request({
    url: '/api/demo/property_decoration_violation',
    method: 'post',
    data
  })
}
export function updatePropertyDecorationViolation(id, data) {
  return request({
    url: '/api/demo/property_decoration_violation',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyDecorationViolation(id) {
  return request({
    url: `/api/demo/property_decoration_violation/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
