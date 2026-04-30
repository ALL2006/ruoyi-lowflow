import request from '@/utils/request'

export function listDeployableProcesses(query) {
  return request({
    url: '/process/start/list',
    method: 'get',
    params: query
  })
}

export function startProcess(data) {
  return request({
    url: '/process/start/submit',
    method: 'post',
    data: data
  })
}

export function myApplications(query) {
  return request({
    url: '/process/start/myApplications',
    method: 'get',
    params: query
  })
}

export function getProcessFormData(businessKey) {
  return request({
    url: '/process/start/formData/' + businessKey,
    method: 'get'
  })
}
