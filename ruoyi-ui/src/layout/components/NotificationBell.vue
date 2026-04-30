<template>
  <el-popover placement="bottom" width="350" trigger="click" @show="loadNotifications">
    <div slot="reference" class="notification-bell">
      <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
        <i class="el-icon-bell" style="font-size: 18px; cursor: pointer;"></i>
      </el-badge>
    </div>
    <div class="notification-panel">
      <div class="notification-header">
        <span>通知</span>
        <el-button type="text" size="mini" @click="handleMarkAllRead" v-if="unreadCount > 0">全部已读</el-button>
      </div>
      <div class="notification-list" v-if="notifications.length > 0">
        <div
          v-for="item in notifications"
          :key="item.id"
          class="notification-item"
          :class="{ unread: item.isRead === 0 }"
          @click="handleRead(item)"
        >
          <div class="notification-title">{{ item.title }}</div>
          <div class="notification-content">{{ item.content }}</div>
          <div class="notification-time">{{ item.createTime }}</div>
        </div>
      </div>
      <div v-else class="notification-empty">暂无通知</div>
    </div>
  </el-popover>
</template>

<script>
import { getUnreadCount, getUnreadNotifications, markAsRead, markAllAsRead } from '@/api/activiti/notification'

export default {
  name: 'NotificationBell',
  data() {
    return {
      unreadCount: 0,
      notifications: []
    }
  },
  created() {
    this.fetchUnreadCount()
    this.timer = setInterval(this.fetchUnreadCount, 60000)
  },
  beforeDestroy() {
    clearInterval(this.timer)
  },
  methods: {
    fetchUnreadCount() {
      getUnreadCount().then(res => {
        this.unreadCount = res.data || 0
      }).catch(() => {})
    },
    loadNotifications() {
      getUnreadNotifications().then(res => {
        this.notifications = res.data || []
      }).catch(() => {})
    },
    handleRead(item) {
      if (item.isRead === 0) {
        markAsRead(item.id).then(() => {
          item.isRead = 1
          this.unreadCount = Math.max(0, this.unreadCount - 1)
        })
      }
    },
    handleMarkAllRead() {
      markAllAsRead().then(() => {
        this.notifications.forEach(n => n.isRead = 1)
        this.unreadCount = 0
      })
    }
  }
}
</script>

<style scoped>
.notification-bell {
  display: inline-block;
  margin: 0 8px;
  vertical-align: middle;
}
.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
  font-weight: bold;
}
.notification-list {
  max-height: 350px;
  overflow-y: auto;
}
.notification-item {
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}
.notification-item:last-child {
  border-bottom: none;
}
.notification-item.unread {
  background: #f0f7ff;
}
.notification-title {
  font-weight: bold;
  font-size: 13px;
  margin-bottom: 4px;
}
.notification-content {
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
}
.notification-time {
  font-size: 11px;
  color: #999;
}
.notification-empty {
  text-align: center;
  color: #999;
  padding: 20px 0;
}
</style>
