import request, { toPageData } from '@/utils/request'

// 业主档案接口：property_owner（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyOwnerList(params) {
  return request({
    url: '/api/demo/property_owner/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyOwner(params) {
  return request({
    url: '/api/demo/property_owner/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyOwnerDetail(id) {
  return request({
    url: `/api/demo/property_owner/${id}`,
    method: 'get'
  })
}
export function createPropertyOwner(data) {
  return request({
    url: '/api/demo/property_owner',
    method: 'post',
    data
  })
}
export function updatePropertyOwner(id, data) {
  return request({
    url: '/api/demo/property_owner',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyOwner(id) {
  return request({
    url: `/api/demo/property_owner/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
