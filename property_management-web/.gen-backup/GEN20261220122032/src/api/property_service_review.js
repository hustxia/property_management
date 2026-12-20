import request, { toPageData } from '@/utils/request'

// 服务评价接口：property_service_review（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyServiceReviewList(params) {
  return request({
    url: '/api/demo/property_service_review/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyServiceReview(params) {
  return request({
    url: '/api/demo/property_service_review/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyServiceReviewDetail(id) {
  return request({
    url: `/api/demo/property_service_review/${id}`,
    method: 'get'
  })
}
export function createPropertyServiceReview(data) {
  return request({
    url: '/api/demo/property_service_review',
    method: 'post',
    data
  })
}
export function updatePropertyServiceReview(id, data) {
  return request({
    url: '/api/demo/property_service_review',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyServiceReview(id) {
  return request({
    url: `/api/demo/property_service_review/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
