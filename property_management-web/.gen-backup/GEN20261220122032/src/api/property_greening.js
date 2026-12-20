import request, { toPageData } from '@/utils/request'

// 绿化养护接口：property_greening（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyGreeningList(params) {
  return request({
    url: '/api/demo/property_greening/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyGreening(params) {
  return request({
    url: '/api/demo/property_greening/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyGreeningDetail(id) {
  return request({
    url: `/api/demo/property_greening/${id}`,
    method: 'get'
  })
}
export function createPropertyGreening(data) {
  return request({
    url: '/api/demo/property_greening',
    method: 'post',
    data
  })
}
export function updatePropertyGreening(id, data) {
  return request({
    url: '/api/demo/property_greening',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyGreening(id) {
  return request({
    url: `/api/demo/property_greening/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
