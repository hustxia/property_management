import request, { toPageData } from '@/utils/request'

// 垃圾清运接口：property_waste_collection（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyWasteCollectionList(params) {
  return request({
    url: '/api/demo/property_waste_collection/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyWasteCollection(params) {
  return request({
    url: '/api/demo/property_waste_collection/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyWasteCollectionDetail(id) {
  return request({
    url: `/api/demo/property_waste_collection/${id}`,
    method: 'get'
  })
}
export function createPropertyWasteCollection(data) {
  return request({
    url: '/api/demo/property_waste_collection',
    method: 'post',
    data
  })
}
export function updatePropertyWasteCollection(id, data) {
  return request({
    url: '/api/demo/property_waste_collection',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyWasteCollection(id) {
  return request({
    url: `/api/demo/property_waste_collection/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
