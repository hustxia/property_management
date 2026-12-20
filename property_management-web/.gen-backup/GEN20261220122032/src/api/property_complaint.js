import request, { toPageData } from '@/utils/request'

// 投诉建议接口：property_complaint（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyComplaintList(params) {
  return request({
    url: '/api/demo/property_complaint/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyComplaint(params) {
  return request({
    url: '/api/demo/property_complaint/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyComplaintDetail(id) {
  return request({
    url: `/api/demo/property_complaint/${id}`,
    method: 'get'
  })
}
export function createPropertyComplaint(data) {
  return request({
    url: '/api/demo/property_complaint',
    method: 'post',
    data
  })
}
export function updatePropertyComplaint(id, data) {
  return request({
    url: '/api/demo/property_complaint',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyComplaint(id) {
  return request({
    url: `/api/demo/property_complaint/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
