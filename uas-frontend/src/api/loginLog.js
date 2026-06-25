import request from '../utils/request'

export function getLoginLogList(params) {
  return request({
    url: '/api/system/login-log/list',
    method: 'get',
    params
  })
}
