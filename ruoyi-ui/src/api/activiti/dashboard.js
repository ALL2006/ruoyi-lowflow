import request from '@/utils/request'

export function getDashboardStats() {
  return request({ url: '/activiti/dashboard/stats', method: 'get' })
}

export function getTaskRanking() {
  return request({ url: '/activiti/dashboard/taskRanking', method: 'get' })
}

export function getTrend() {
  return request({ url: '/activiti/dashboard/trend', method: 'get' })
}
