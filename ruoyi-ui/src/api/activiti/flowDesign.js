import request from '@/utils/request'

export function listDesign(query) {
  return request({
    url: '/activiti/design/list',
    method: 'get',
    params: query
  })
}

export function getDesign(id) {
  return request({
    url: '/activiti/design/load/' + id,
    method: 'get'
  })
}

export function saveDesign(data) {
  return request({
    url: '/activiti/design/save',
    method: 'post',
    data: data
  })
}

export function deployDesign(id) {
  return request({
    url: '/activiti/design/deploy?id=' + id,
    method: 'post'
  })
}

export function delDesign(id) {
  return request({
    url: '/activiti/design/' + id,
    method: 'delete'
  })
}

export function cloneFromTemplate(data) {
  return request({
    url: '/activiti/design/clone',
    method: 'post',
    data: data
  })
}
