import request from '../utils/request'

export function getOperationLogList(params) {
  return request({
    url: '/api/system/operation-log/list',
    method: 'get',
    params
  })
}

export function getOperationLogModules() {
  return request({
    url: '/api/system/operation-log/modules',
    method: 'get'
  })
}
