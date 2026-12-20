import request, { toPageData } from '@/utils/request'

// 装修申请接口：property_decoration_apply（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyDecorationApplyList(params) {
  return request({
    url: '/api/demo/property_decoration_apply/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyDecorationApply(params) {
  return request({
    url: '/api/demo/property_decoration_apply/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyDecorationApplyDetail(id) {
  return request({
    url: `/api/demo/property_decoration_apply/${id}`,
    method: 'get'
  })
}
export function createPropertyDecorationApply(data) {
  return request({
    url: '/api/demo/property_decoration_apply',
    method: 'post',
    data
  })
}
export function updatePropertyDecorationApply(id, data) {
  return request({
    url: '/api/demo/property_decoration_apply',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyDecorationApply(id) {
  return request({
    url: `/api/demo/property_decoration_apply/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
