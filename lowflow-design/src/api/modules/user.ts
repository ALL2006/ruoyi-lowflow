import http from '@/api/index'

export interface User {
  id: string | number
  username: string
  name: string
  avatar: string
}

/**
 * 获取用户信息（通过userId）
 */
export const getByUsername = (username: string) => {
  return http.get<any>(`/system/user/getInfo`).then((res: any) => {
    return res
  })
}

/**
 * 查询用户列表 - 适配若依 /system/user/list
 */
export const getList = (userIds?: string[]) => {
  return http.get<any>('/system/user/list', { pageNum: 1, pageSize: 9999 }).then((res: any) => {
    const rows = res.rows || res.data || []
    return rows.map((u: any) => ({
      id: u.userId,
      username: u.userName,
      name: u.nickName || u.userName,
      avatar: u.avatar
    }))
  })
}
