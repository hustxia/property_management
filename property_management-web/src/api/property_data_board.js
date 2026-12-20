import request from '@/utils/request'

// 数据看板与报表接口（经网关 /api/demo 转发到 /property_data_board）
// 看板全部为只读聚合，权限点统一为 property_management_property_data_board:list

export function getDataBoardOverview(params) {
  return request({
    url: '/api/demo/property_data_board/overview',
    method: 'get',
    params
  })
}

export function getDataBoardProjects() {
  return request({
    url: '/api/demo/property_data_board/projects',
    method: 'get'
  })
}

export function getFeeTrendDetail(params) {
  return request({
    url: '/api/demo/property_data_board/fee-trend/detail',
    method: 'get',
    params
  })
}

export function getArrearsAgingDetail(params) {
  return request({
    url: '/api/demo/property_data_board/arrears-aging/detail',
    method: 'get',
    params
  })
}

export function getRepairTimelinessDetail(params) {
  return request({
    url: '/api/demo/property_data_board/repair-timeliness/detail',
    method: 'get',
    params
  })
}

export function getTicketTimelinessDetail(params) {
  return request({
    url: '/api/demo/property_data_board/ticket-timeliness/detail',
    method: 'get',
    params
  })
}

export function exportDataBoard(data) {
  return request({
    url: '/api/demo/property_data_board/export',
    method: 'post',
    data: data || {},
    responseType: 'blob'
  })
}
