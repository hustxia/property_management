import request, { toPageData } from '@/utils/request'

// 公告通知接口：property_notice（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyNoticeList(params) {
  return request({
    url: '/api/demo/property_notice/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyNotice(params) {
  return request({
    url: '/api/demo/property_notice/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyNoticeDetail(id) {
  return request({
    url: `/api/demo/property_notice/${id}`,
    method: 'get'
  })
}
export function createPropertyNotice(data) {
  return request({
    url: '/api/demo/property_notice',
    method: 'post',
    data
  })
}
export function updatePropertyNotice(id, data) {
  return request({
    url: '/api/demo/property_notice',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyNotice(id) {
  return request({
    url: `/api/demo/property_notice/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
