import request, { toPageData } from '@/utils/request'

// 异常事件接口：property_abnormal_event（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyAbnormalEventList(params) {
  return request({
    url: '/api/demo/property_abnormal_event/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyAbnormalEvent(params) {
  return request({
    url: '/api/demo/property_abnormal_event/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyAbnormalEventDetail(id) {
  return request({
    url: `/api/demo/property_abnormal_event/${id}`,
    method: 'get'
  })
}
export function createPropertyAbnormalEvent(data) {
  return request({
    url: '/api/demo/property_abnormal_event',
    method: 'post',
    data
  })
}
export function updatePropertyAbnormalEvent(id, data) {
  return request({
    url: '/api/demo/property_abnormal_event',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyAbnormalEvent(id) {
  return request({
    url: `/api/demo/property_abnormal_event/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
