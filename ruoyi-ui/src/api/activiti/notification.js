import request from '@/utils/request'

export function getUnreadNotifications() {
  return request({ url: '/notification/unread', method: 'get' })
}

export function getUnreadCount() {
  return request({ url: '/notification/unreadCount', method: 'get' })
}

export function getAllNotifications() {
  return request({ url: '/notification/list', method: 'get' })
}

export function markAsRead(id) {
  return request({ url: '/notification/read/' + id, method: 'put' })
}

export function markAllAsRead() {
  return request({ url: '/notification/readAll', method: 'put' })
}
