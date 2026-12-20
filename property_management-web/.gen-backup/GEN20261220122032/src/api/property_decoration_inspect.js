import request, { toPageData } from '@/utils/request'

// 装修巡查接口：property_decoration_inspect（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyDecorationInspectList(params) {
  return request({
    url: '/api/demo/property_decoration_inspect/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyDecorationInspect(params) {
  return request({
    url: '/api/demo/property_decoration_inspect/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyDecorationInspectDetail(id) {
  return request({
    url: `/api/demo/property_decoration_inspect/${id}`,
    method: 'get'
  })
}
export function createPropertyDecorationInspect(data) {
  return request({
    url: '/api/demo/property_decoration_inspect',
    method: 'post',
    data
  })
}
export function updatePropertyDecorationInspect(id, data) {
  return request({
    url: '/api/demo/property_decoration_inspect',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyDecorationInspect(id) {
  return request({
    url: `/api/demo/property_decoration_inspect/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
