import request, { toPageData } from '@/utils/request'

// 回访记录接口：property_callback（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyCallbackList(params) {
  return request({
    url: '/api/demo/property_callback/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyCallback(params) {
  return request({
    url: '/api/demo/property_callback/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyCallbackDetail(id) {
  return request({
    url: `/api/demo/property_callback/${id}`,
    method: 'get'
  })
}
export function createPropertyCallback(data) {
  return request({
    url: '/api/demo/property_callback',
    method: 'post',
    data
  })
}
export function updatePropertyCallback(id, data) {
  return request({
    url: '/api/demo/property_callback',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyCallback(id) {
  return request({
    url: `/api/demo/property_callback/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
