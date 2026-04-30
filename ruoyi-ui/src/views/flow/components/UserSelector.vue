<template>
  <div class="user-selector">
    <div class="selected-users" v-if="selectedUsers.length">
      <div class="user-tag" v-for="user in selectedUsers" :key="user.userId">
        <el-avatar :size="24" :src="user.avatar | avatarFilter">{{ user.nickName && user.nickName[0] }}</el-avatar>
        <span class="user-name">{{ user.nickName }}</span>
        <i class="el-icon-close remove-btn" @click="removeUser(user)" />
      </div>
    </div>
    <el-popover placement="bottom-start" width="360" trigger="click" v-model="popoverVisible">
      <div class="user-popover">
        <el-input v-model="searchKey" placeholder="搜索用户名" prefix-icon="el-icon-search" size="small" clearable @input="handleSearch" />
        <div class="user-list" v-loading="loading">
          <div
            v-for="user in filteredUsers"
            :key="user.userId"
            class="user-option"
            :class="{ selected: isSelected(user) }"
            @click="toggleUser(user)"
          >
            <el-avatar :size="28" :src="user.avatar | avatarFilter">{{ user.nickName && user.nickName[0] }}</el-avatar>
            <div class="user-info">
              <span class="name">{{ user.nickName }}</span>
              <span class="dept">{{ user.dept && user.dept.deptName }}</span>
            </div>
            <i v-if="isSelected(user)" class="el-icon-check check-icon" />
          </div>
        </div>
      </div>
      <el-button slot="reference" size="small" icon="el-icon-plus">选择人员</el-button>
    </el-popover>
  </div>
</template>

<script>
import { listUser } from '@/api/system/user'

export default {
  name: 'UserSelector',
  props: {
    value: { type: String, default: '' }
  },
  filters: {
    avatarFilter(avatar) {
      if (!avatar) return ''
      if (avatar.startsWith('http')) return avatar
      return process.env.VUE_APP_BASE_API + avatar
    }
  },
  data() {
    return {
      popoverVisible: false,
      searchKey: '',
      loading: false,
      allUsers: [],
      selectedUsers: []
    }
  },
  computed: {
    filteredUsers() {
      if (!this.searchKey) return this.allUsers
      const key = this.searchKey.toLowerCase()
      return this.allUsers.filter(u =>
        (u.nickName && u.nickName.toLowerCase().includes(key)) ||
        (u.userName && u.userName.toLowerCase().includes(key))
      )
    }
  },
  created() {
    this.loadUsers()
    this.initSelected()
  },
  watch: {
    value() {
      this.initSelected()
    }
  },
  methods: {
    loadUsers() {
      this.loading = true
      listUser({ pageNum: 1, pageSize: 200 }).then(res => {
        this.allUsers = res.rows || []
      }).finally(() => {
        this.loading = false
      })
    },
    initSelected() {
      if (!this.value) {
        this.selectedUsers = []
        return
      }
      const ids = this.value.split(',').filter(Boolean).map(Number)
      this.selectedUsers = this.allUsers.filter(u => ids.includes(u.userId))
      if (ids.length > 0 && this.selectedUsers.length === 0) {
        this.selectedUsers = ids.map(id => ({ userId: id, nickName: '用户' + id }))
      }
    },
    isSelected(user) {
      return this.selectedUsers.some(u => u.userId === user.userId)
    },
    toggleUser(user) {
      if (this.isSelected(user)) {
        this.removeUser(user)
      } else {
        this.selectedUsers.push(user)
        this.emitValue()
      }
    },
    removeUser(user) {
      this.selectedUsers = this.selectedUsers.filter(u => u.userId !== user.userId)
      this.emitValue()
    },
    emitValue() {
      const ids = this.selectedUsers.map(u => u.userId).join(',')
      this.$emit('input', ids)
      this.$emit('change', this.selectedUsers)
    },
    handleSearch() {
      // filteredUsers is computed, auto-updates
    }
  }
}
</script>

<style scoped>
.user-selector {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}
.selected-users {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.user-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  background: #f0f2f5;
  border-radius: 4px;
  font-size: 13px;
}
.user-name {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.remove-btn {
  cursor: pointer;
  color: #999;
  margin-left: 2px;
}
.remove-btn:hover {
  color: #ff4d4f;
}
.user-popover {
  max-height: 320px;
}
.user-list {
  margin-top: 8px;
  max-height: 260px;
  overflow-y: auto;
}
.user-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  cursor: pointer;
  border-radius: 4px;
  transition: background 0.2s;
}
.user-option:hover {
  background: #f5f7fa;
}
.user-option.selected {
  background: #e6f7ff;
}
.user-info {
  flex: 1;
  min-width: 0;
}
.user-info .name {
  font-size: 14px;
  color: #333;
}
.user-info .dept {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}
.check-icon {
  color: #1890FF;
  font-size: 16px;
}
</style>
