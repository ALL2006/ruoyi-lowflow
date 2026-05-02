import request from '@/utils/request'

export function listAllInstances(query) {
  return request({
    url: '/process/start/allInstances',
    method: 'get',
    params: query
  })
}

export function getTimeline(instanceId) {
  return request({
    url: '/activitiHistory/timeline',
    method: 'get',
    params: { instanceId }
  })
}
