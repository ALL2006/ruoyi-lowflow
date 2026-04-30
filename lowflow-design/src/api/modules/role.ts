import http from '@/api/index'

export interface Role {
  id: string | number
  name: string
}

/**
 * 查询角色列表 - 适配若依 /system/role/list
 */
export const getList = (roleIds?: string[]) => {
  return http.get<any>('/system/role/list', { pageNum: 1, pageSize: 9999 }).then((res: any) => {
    const rows = res.rows || res.data || []
    return rows.map((r: any) => ({
      id: r.roleId,
      name: r.roleName
    }))
  })
}

/**
 * 获取角色信息 - 通过角色ID
 */
export const getById = (id: string) => {
  return http.get<any>('/system/role/list', { pageNum: 1, pageSize: 9999 }).then((res: any) => {
    const rows = res.rows || res.data || []
    return rows.find((r: any) => String(r.roleId) === String(id))
  })
}
