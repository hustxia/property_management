import request, { toPageData } from '@/utils/request'

// 业主报修接口：property_repair（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyRepairList(params) {
  return request({
    url: '/api/demo/property_repair/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyRepair(params) {
  return request({
    url: '/api/demo/property_repair/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyRepairDetail(id) {
  return request({
    url: `/api/demo/property_repair/${id}`,
    method: 'get'
  })
}
export function createPropertyRepair(data) {
  return request({
    url: '/api/demo/property_repair',
    method: 'post',
    data
  })
}
export function updatePropertyRepair(id, data) {
  return request({
    url: '/api/demo/property_repair',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyRepair(id) {
  return request({
    url: `/api/demo/property_repair/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
// 流转动作：后端带状态校验，非法流转返回 400（例如重复受理、跳过处理直接复核）
export function acceptPropertyRepair(id, data) {
  return request({
    url: `/api/demo/property_repair/${id}/accept`,
    method: 'post',
    data: data || {}
  })
}
export function finishPropertyRepair(id, data) {
  return request({
    url: `/api/demo/property_repair/${id}/finish`,
    method: 'post',
    data: data || {}
  })
}
export function reviewPropertyRepair(id, data) {
  return request({
    url: `/api/demo/property_repair/${id}/review`,
    method: 'post',
    data: data || {}
  })
}