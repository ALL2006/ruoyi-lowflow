import request from '@/utils/request'

export function getCcList(query) {
  return request({
    url: '/cc/myList',
    method: 'get',
    params: query
  })
}

export function getCcUnreadCount() {
  return request({
    url: '/cc/unreadCount',
    method: 'get'
  })
}

export function markCcAsRead(id) {
  return request({
    url: '/cc/read/' + id,
    method: 'put'
  })
}

export function markCcAllAsRead() {
  return request({
    url: '/cc/readAll',
    method: 'put'
  })
}
