import request, { toPageData } from '@/utils/request'

// 访客登记接口：property_visitor（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyVisitorList(params) {
  return request({
    url: '/api/demo/property_visitor/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyVisitor(params) {
  return request({
    url: '/api/demo/property_visitor/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyVisitorDetail(id) {
  return request({
    url: `/api/demo/property_visitor/${id}`,
    method: 'get'
  })
}
export function createPropertyVisitor(data) {
  return request({
    url: '/api/demo/property_visitor',
    method: 'post',
    data
  })
}
export function updatePropertyVisitor(id, data) {
  return request({
    url: '/api/demo/property_visitor',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyVisitor(id) {
  return request({
    url: `/api/demo/property_visitor/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
