import request, { toPageData } from '@/utils/request'

// 服务申请接口：property_service_request（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyServiceRequestList(params) {
  return request({
    url: '/api/demo/property_service_request/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyServiceRequest(params) {
  return request({
    url: '/api/demo/property_service_request/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyServiceRequestDetail(id) {
  return request({
    url: `/api/demo/property_service_request/${id}`,
    method: 'get'
  })
}
export function createPropertyServiceRequest(data) {
  return request({
    url: '/api/demo/property_service_request',
    method: 'post',
    data
  })
}
export function updatePropertyServiceRequest(id, data) {
  return request({
    url: '/api/demo/property_service_request',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyServiceRequest(id) {
  return request({
    url: `/api/demo/property_service_request/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
