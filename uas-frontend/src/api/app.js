import request from '../utils/request'

export function getAppList(params) {
  return request({
    url: '/api/uas/app/list',
    method: 'get',
    params
  })
}

export function addApp(data) {
  return request({
    url: '/api/uas/app',
    method: 'post',
    data
  })
}

export function updateApp(data) {
  return request({
    url: '/api/uas/app',
    method: 'put',
    data
  })
}

export function deleteApp(id) {
  return request({
    url: `/api/uas/app/${id}`,
    method: 'delete'
  })
}
