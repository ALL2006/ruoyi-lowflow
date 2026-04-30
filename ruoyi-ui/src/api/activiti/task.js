import request from '@/utils/request'

// 查询task列表
export function listTask(query) {
  return request({
    url: '/task/list',
    method: 'get',
    params: query
  })
}

// 查询表单
export function formDataShow(taskID) {
  return request({
    url: '/task/formDataShow/'+taskID,
    method: 'get',
  })
}

// 查询表单
export function formDataSave(taskID,data) {
  return request({
    url: '/task/formDataSave/'+taskID,
    method: 'post',
    data:data
  })
}

// 审批任务（带意见）
export function approveTask(taskID, data) {
  return request({
    url: '/task/approve/' + taskID,
    method: 'post',
    data: data
  })
}

// 退回任务
export function rejectTask(taskID, data) {
  return request({
    url: '/task/reject/' + taskID,
    method: 'post',
    data: data
  })
}

// 转办任务
export function transferTask(taskID, data) {
  return request({
    url: '/task/transfer/' + taskID,
    method: 'post',
    data: data
  })
}

// 查询用户列表（转办用）
export function listUsers() {
  return request({
    url: '/system/user/listAll',
    method: 'get'
  })
}

// 获取流程发起时的表单数据（动态表单审批用）
export function getStartFormData(taskID) {
  return request({
    url: '/task/startFormData/' + taskID,
    method: 'get'
  })
}




