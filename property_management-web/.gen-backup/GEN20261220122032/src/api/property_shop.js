import request, { toPageData } from '@/utils/request'

// 商铺台账接口：property_shop（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyShopList(params) {
  return request({
    url: '/api/demo/property_shop/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyShop(params) {
  return request({
    url: '/api/demo/property_shop/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyShopDetail(id) {
  return request({
    url: `/api/demo/property_shop/${id}`,
    method: 'get'
  })
}
export function createPropertyShop(data) {
  return request({
    url: '/api/demo/property_shop',
    method: 'post',
    data
  })
}
export function updatePropertyShop(id, data) {
  return request({
    url: '/api/demo/property_shop',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyShop(id) {
  return request({
    url: `/api/demo/property_shop/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
