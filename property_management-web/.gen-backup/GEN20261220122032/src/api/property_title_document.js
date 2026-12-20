import request, { toPageData } from '@/utils/request'

// 产权资料接口：property_title_document（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyTitleDocumentList(params) {
  return request({
    url: '/api/demo/property_title_document/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyTitleDocument(params) {
  return request({
    url: '/api/demo/property_title_document/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyTitleDocumentDetail(id) {
  return request({
    url: `/api/demo/property_title_document/${id}`,
    method: 'get'
  })
}
export function createPropertyTitleDocument(data) {
  return request({
    url: '/api/demo/property_title_document',
    method: 'post',
    data
  })
}
export function updatePropertyTitleDocument(id, data) {
  return request({
    url: '/api/demo/property_title_document',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyTitleDocument(id) {
  return request({
    url: `/api/demo/property_title_document/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
