import request, { toPageData } from '@/utils/request'

// 装修验收接口：property_decoration_accept（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyDecorationAcceptList(params) {
  return request({
    url: '/api/demo/property_decoration_accept/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyDecorationAccept(params) {
  return request({
    url: '/api/demo/property_decoration_accept/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyDecorationAcceptDetail(id) {
  return request({
    url: `/api/demo/property_decoration_accept/${id}`,
    method: 'get'
  })
}
export function createPropertyDecorationAccept(data) {
  return request({
    url: '/api/demo/property_decoration_accept',
    method: 'post',
    data
  })
}
export function updatePropertyDecorationAccept(id, data) {
  return request({
    url: '/api/demo/property_decoration_accept',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyDecorationAccept(id) {
  return request({
    url: `/api/demo/property_decoration_accept/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
