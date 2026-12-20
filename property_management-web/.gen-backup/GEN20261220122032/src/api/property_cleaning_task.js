import request, { toPageData } from '@/utils/request'

// 保洁任务接口：property_cleaning_task（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyCleaningTaskList(params) {
  return request({
    url: '/api/demo/property_cleaning_task/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyCleaningTask(params) {
  return request({
    url: '/api/demo/property_cleaning_task/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyCleaningTaskDetail(id) {
  return request({
    url: `/api/demo/property_cleaning_task/${id}`,
    method: 'get'
  })
}
export function createPropertyCleaningTask(data) {
  return request({
    url: '/api/demo/property_cleaning_task',
    method: 'post',
    data
  })
}
export function updatePropertyCleaningTask(id, data) {
  return request({
    url: '/api/demo/property_cleaning_task',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyCleaningTask(id) {
  return request({
    url: `/api/demo/property_cleaning_task/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
