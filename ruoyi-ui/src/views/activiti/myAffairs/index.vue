<template>
  <div class="my-affairs-container">
    <!-- 左侧导航 -->
    <div class="affairs-sidebar">
      <div class="sidebar-header">
        <i class="el-icon-s-home"></i>
        <span>我的事务</span>
      </div>
      <div class="sidebar-menu">
        <div
          v-for="item in menuItems"
          :key="item.key"
          :class="['menu-item', { 'menu-item--active': activeSection === item.key }]"
          @click="handleSectionChange(item.key)"
        >
          <i :class="item.icon"></i>
          <span class="menu-label">{{ item.label }}</span>
          <span v-if="item.key === 'todo' && todoCount > 0" class="menu-badge">{{ todoCount }}</span>
          <span v-if="item.key === 'cc' && ccCount > 0" class="menu-badge">{{ ccCount }}</span>
          <span v-if="item.key === 'notice' && noticeCount > 0" class="menu-badge">{{ noticeCount }}</span>
        </div>
      </div>
    </div>

    <!-- 右侧内容区 -->
    <div class="affairs-content">
      <!-- 发起流程 -->
      <div v-if="activeSection === 'start'" class="content-wrapper">
        <process-start />
      </div>

      <!-- 我的待办 -->
      <div v-if="activeSection === 'todo'" class="content-wrapper">
        <task-list />
      </div>

      <!-- 已办任务 -->
      <div v-if="activeSection === 'done'" class="content-wrapper">
        <div class="app-container" style="background:#fff;border-radius:10px;padding:20px;box-shadow:0 1px 6px rgba(0,0,0,0.06)">
          <el-table v-loading="doneLoading" :data="doneList" stripe>
            <el-table-column label="流程名称" align="center" prop="processName" min-width="120" />
            <el-table-column label="状态" align="center" width="100">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 'completed' ? 'success' : scope.row.status === 'terminated' ? 'danger' : ''" size="small">
                  {{ scope.row.status === 'completed' ? '已完成' : scope.row.status === 'terminated' ? '已终止' : '进行中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="发起时间" align="center" prop="startTime" width="160" />
            <el-table-column label="完成时间" align="center" width="160">
              <template slot-scope="scope">
                <span>{{ scope.row.endTime || '—' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="100">
              <template slot-scope="scope">
                <el-button size="mini" type="text" icon="el-icon-view" @click="viewDoneDetail(scope.row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!doneLoading && doneList.length === 0" description="暂无已办任务" />
        </div>
      </div>

      <!-- 我发起的 -->
      <div v-if="activeSection === 'mine'" class="content-wrapper">
        <my-application />
      </div>

      <!-- 抄送我的 -->
      <div v-if="activeSection === 'cc'" class="content-wrapper">
        <div class="app-container" style="background:#fff;border-radius:10px;padding:20px;box-shadow:0 1px 6px rgba(0,0,0,0.06)">
          <div class="notice-header">
            <h3 style="margin: 0">抄送我的</h3>
            <el-button size="small" type="primary" plain @click="handleCcMarkAllRead" :disabled="ccCount === 0">全部已读</el-button>
          </div>
          <el-table v-loading="ccLoading" :data="ccList" stripe>
            <el-table-column label="流程名称" min-width="140" show-overflow-tooltip>
              <template slot-scope="scope">
                <span>{{ scope.row.processName || '—' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="抄送节点" prop="taskName" width="120" align="center" />
            <el-table-column label="抄送人" prop="senderId" width="100" align="center">
              <template slot-scope="scope">
                <span>{{ scope.row.senderId || '系统' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="抄送时间" prop="createTime" width="160" align="center" />
            <el-table-column label="状态" width="80" align="center">
              <template slot-scope="scope">
                <el-tag :type="scope.row.readStatus === 1 ? 'info' : 'danger'" size="mini">
                  {{ scope.row.readStatus === 1 ? '已读' : '未读' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140" align="center">
              <template slot-scope="scope">
                <el-button size="mini" type="text" icon="el-icon-view" @click="viewCcDetail(scope.row)">详情</el-button>
                <el-button v-if="scope.row.readStatus !== 1" size="mini" type="text" @click="handleCcMarkRead(scope.row)">标为已读</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!ccLoading && ccList.length === 0" description="暂无抄送记录" />
        </div>
      </div>

      <!-- 通知消息 -->
      <div v-if="activeSection === 'notice'" class="content-wrapper">
        <div class="app-container" style="background:#fff;border-radius:10px;padding:20px;box-shadow:0 1px 6px rgba(0,0,0,0.06)">
          <div class="notice-header">
            <h3 style="margin: 0">通知消息</h3>
            <el-button size="small" type="primary" plain @click="handleMarkAllRead" :disabled="noticeCount === 0">全部已读</el-button>
          </div>
          <el-table v-loading="noticeLoading" :data="notifications" stripe>
            <el-table-column label="消息类型" width="100" align="center">
              <template slot-scope="scope">
                <el-tag size="mini" :type="noticeTypeTag(scope.row.type)">{{ noticeTypeText(scope.row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="消息内容" prop="content" min-width="300" show-overflow-tooltip />
            <el-table-column label="时间" prop="createTime" width="160" />
            <el-table-column label="状态" width="80" align="center">
              <template slot-scope="scope">
                <el-tag :type="scope.row.readStatus === 1 ? 'info' : 'danger'" size="mini">
                  {{ scope.row.readStatus === 1 ? '已读' : '未读' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template slot-scope="scope">
                <el-button v-if="scope.row.readStatus !== 1" size="mini" type="text" @click="handleMarkRead(scope.row)">标为已读</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!noticeLoading && notifications.length === 0" description="暂无通知消息" />
        </div>
      </div>
    </div>

    <!-- 已办任务/抄送详情弹窗 -->
    <el-dialog title="详情" :visible.sync="doneDetailOpen" v-if="doneDetailOpen" width="700px" append-to-body>
      <div v-loading="doneDetailLoading">
        <h4 style="margin-top:0">{{ doneDetailData.processName }}</h4>
        <el-descriptions :column="2" border size="small" style="margin-bottom:15px">
          <el-descriptions-item label="发起时间">{{ doneDetailData.startTime }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ doneDetailData.endTime || '—' }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">申请表单</el-divider>
        <form-renderer
          v-if="doneDetailFormJson"
          ref="doneDetailFormRenderer"
          :formJson="doneDetailFormJson"
          :formData="doneDetailFormData"
          mode="readonly"
        />
        <el-empty v-else description="暂无表单数据"></el-empty>
      </div>
      <div slot="footer">
        <el-button @click="doneDetailOpen = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import ProcessStart from '@/views/activiti/start/index'
import TaskList from '@/views/activiti/task/index'
import MyApplication from '@/views/activiti/application/index'
import FormRenderer from '@/components/FormRenderer'
import { listTask } from '@/api/activiti/task'
import { myApplications, getProcessFormData } from '@/api/activiti/processStart'
import { buildFormDataMap } from '@/utils/formData'
import { getCcList, getCcUnreadCount, markCcAsRead, markCcAllAsRead } from '@/api/activiti/cc'
import { getAllNotifications, getUnreadCount, markAsRead, markAllAsRead } from '@/api/activiti/notification'

export default {
  name: 'MyAffairs',
  components: { ProcessStart, TaskList, MyApplication, FormRenderer },
  data() {
    return {
      activeSection: 'start',
      todoCount: 0,
      ccCount: 0,
      noticeCount: 0,
      menuItems: [
        { key: 'start', icon: 'el-icon-s-promotion', label: '发起流程' },
        { key: 'todo', icon: 'el-icon-s-check', label: '我的待办' },
        { key: 'done', icon: 'el-icon-circle-check', label: '已办任务' },
        { key: 'mine', icon: 'el-icon-s-order', label: '我发起的' },
        { key: 'cc', icon: 'el-icon-message', label: '抄送我的' },
        { key: 'notice', icon: 'el-icon-bell', label: '通知消息' }
      ],
      doneLoading: false,
      doneList: [],
      // 详情弹窗
      doneDetailOpen: false,
      doneDetailLoading: false,
      doneDetailData: {},
      doneDetailFormJson: '',
      doneDetailFormData: {},
      // 抄送
      ccLoading: false,
      ccList: [],
      // 通知
      noticeLoading: false,
      notifications: []
    }
  },
  watch: {
    activeSection(val) {
      if (val === 'done') this.loadDoneList()
      if (val === 'cc') this.loadCcList()
      if (val === 'notice') this.loadNotifications()
      if (val === 'todo') this.loadTodoCount()
    }
  },
  created() {
    this.loadTodoCount()
    this.loadCcCount()
    this.loadNoticeCount()
  },
  methods: {
    handleSectionChange(key) {
      this.activeSection = key
    },
    loadTodoCount() {
      listTask({ pageNum: 1, pageSize: 1 }).then(res => {
        this.todoCount = res.total || 0
      }).catch(() => {})
    },
    // 抄送相关
    loadCcCount() {
      getCcUnreadCount().then(res => {
        this.ccCount = res.data || 0
      }).catch(() => {})
    },
    loadCcList() {
      this.ccLoading = true
      getCcList().then(res => {
        this.ccList = res.rows || res.data || []
      }).catch(() => {
        this.ccList = []
      }).finally(() => {
        this.ccLoading = false
      })
    },
    handleCcMarkRead(row) {
      markCcAsRead(row.id).then(() => {
        row.readStatus = 1
        this.ccCount = Math.max(0, this.ccCount - 1)
      })
    },
    handleCcMarkAllRead() {
      markCcAllAsRead().then(() => {
        this.ccList.forEach(n => { n.readStatus = 1 })
        this.ccCount = 0
        this.$message.success('已全部标记为已读')
      })
    },
    viewCcDetail(row) {
      if (row.readStatus !== 1) {
        markCcAsRead(row.id).then(() => {
          row.readStatus = 1
          this.ccCount = Math.max(0, this.ccCount - 1)
        })
      }
      this.doneDetailData = { processName: row.processName, startTime: row.createTime, endTime: null }
      this.doneDetailFormJson = ''
      this.doneDetailFormData = {}
      this.doneDetailOpen = true
      this.doneDetailLoading = true
      if (row.businessKey) {
        getProcessFormData(row.businessKey).then(res => {
          if (res.data) {
            this.doneDetailFormJson = res.data.formJson || ''
            this.doneDetailFormData = buildFormDataMap(res.data.formData)
          }
        }).finally(() => {
          this.doneDetailLoading = false
        })
      } else {
        this.doneDetailLoading = false
      }
    },
    // 通知相关
    loadNoticeCount() {
      getUnreadCount().then(res => {
        this.noticeCount = res.data || 0
      }).catch(() => {})
    },
    loadNotifications() {
      this.noticeLoading = true
      getAllNotifications().then(res => {
        this.notifications = res.data || []
      }).catch(() => {
        this.notifications = []
      }).finally(() => {
        this.noticeLoading = false
      })
    },
    handleMarkRead(row) {
      markAsRead(row.id).then(() => {
        row.readStatus = 1
        this.noticeCount = Math.max(0, this.noticeCount - 1)
      })
    },
    handleMarkAllRead() {
      markAllAsRead().then(() => {
        this.notifications.forEach(n => { n.readStatus = 1 })
        this.noticeCount = 0
        this.$message.success('已全部标记为已读')
      })
    },
    noticeTypeText(type) {
      const map = { task_assign: '任务', task_complete: '完成', cc: '抄送', system: '系统' }
      return map[type] || '通知'
    },
    noticeTypeTag(type) {
      const map = { task_assign: 'warning', task_complete: 'success', cc: '', system: 'info' }
      return map[type] || ''
    },
    // 已办任务
    loadDoneList() {
      this.doneLoading = true
      myApplications({ status: 'completed' }).then(res => {
        this.doneList = res.rows || res.data || []
      }).catch(() => {
        this.doneList = []
      }).finally(() => {
        this.doneLoading = false
      })
    },
    viewDoneDetail(row) {
      this.doneDetailData = row
      this.doneDetailFormJson = ''
      this.doneDetailFormData = {}
      this.doneDetailOpen = true
      this.doneDetailLoading = true
      getProcessFormData(row.businessKey).then(res => {
        if (res.data) {
          this.doneDetailFormJson = res.data.formJson || ''
          this.doneDetailFormData = buildFormDataMap(res.data.formData)
        }
      }).finally(() => {
        this.doneDetailLoading = false
      })
    }
  }
}
</script>

<style scoped>
.my-affairs-container {
  display: flex;
  height: calc(100vh - 84px);
  background: #f0f2f5;
}

/* 左侧导航 */
.affairs-sidebar {
  width: 220px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 8px rgba(0,0,0,0.03);
}
.sidebar-header {
  padding: 22px 20px 18px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 8px;
}
.sidebar-header i {
  color: #409EFF;
  font-size: 18px;
}

/* 自定义菜单 */
.sidebar-menu {
  padding: 8px 0;
  flex: 1;
  overflow-y: auto;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 14px 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #606266;
  font-size: 14px;
  position: relative;
  margin: 2px 8px;
  border-radius: 8px;
}
.menu-item i {
  font-size: 18px;
  margin-right: 10px;
  width: 18px;
  text-align: center;
  color: #909399;
  transition: color 0.2s ease;
}
.menu-item:hover {
  background: #f5f7fa;
  color: #303133;
}
.menu-item--active {
  background: #ecf5ff;
  color: #409EFF;
  font-weight: 500;
}
.menu-item--active::before {
  content: '';
  position: absolute;
  left: -8px;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 20px;
  border-radius: 0 3px 3px 0;
  background: #409EFF;
}
.menu-item--active i {
  color: #409EFF;
}
.menu-label {
  flex: 1;
}
.menu-badge {
  background: #f56c6c;
  color: #fff;
  font-size: 11px;
  padding: 2px 7px;
  border-radius: 10px;
  line-height: 1;
  font-weight: 500;
  min-width: 18px;
  text-align: center;
}

/* 右侧内容 */
.affairs-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}
.content-wrapper {
  background: #fff;
  border-radius: 8px;
  min-height: 100%;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
}
.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
</style>
