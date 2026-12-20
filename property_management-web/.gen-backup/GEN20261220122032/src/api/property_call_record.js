import request, { toPageData } from '@/utils/request'

// 呼叫记录接口：property_call_record（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyCallRecordList(params) {
  return request({
    url: '/api/demo/property_call_record/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyCallRecord(params) {
  return request({
    url: '/api/demo/property_call_record/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyCallRecordDetail(id) {
  return request({
    url: `/api/demo/property_call_record/${id}`,
    method: 'get'
  })
}
export function createPropertyCallRecord(data) {
  return request({
    url: '/api/demo/property_call_record',
    method: 'post',
    data
  })
}
export function updatePropertyCallRecord(id, data) {
  return request({
    url: '/api/demo/property_call_record',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyCallRecord(id) {
  return request({
    url: `/api/demo/property_call_record/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
