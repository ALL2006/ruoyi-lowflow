<template>
  <div class="dashboard-container">
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <!-- ==================== Tab 1: 流程模型 ==================== -->
      <el-tab-pane label="流程模型" name="model">
        <div class="design-container">
          <div class="design-sidebar">
            <div class="sidebar-header">
              <i class="el-icon-folder-opened"></i>
              <span>流程分组</span>
            </div>
            <div class="sidebar-menu">
              <div
                :class="['menu-item', { 'menu-item--active': activeGroup === '' }]"
                @click="handleGroupChange('')"
              >
                <i class="el-icon-menu"></i>
                <span class="menu-label">全部流程</span>
                <span class="menu-count">{{ allDesignTotal }}</span>
              </div>
              <div
                v-for="group in groupList"
                :key="group.value"
                :class="['menu-item', { 'menu-item--active': activeGroup === group.value }]"
                @click="handleGroupChange(group.value)"
              >
                <i class="el-icon-folder"></i>
                <span class="menu-label">{{ group.label }}</span>
                <span class="menu-count">{{ getGroupCount(group.value) }}</span>
              </div>
            </div>
          </div>

          <div class="design-main">
            <div class="design-content">
              <div class="search-section">
                <el-form :model="designQuery" ref="designQueryForm" :inline="true" v-show="showSearch">
                  <el-form-item label="流程名称" prop="name">
                    <el-input v-model="designQuery.name" placeholder="请输入流程名称" clearable size="small" @keyup.enter.native="handleDesignQuery" />
                  </el-form-item>
                  <el-form-item label="流程编码" prop="code">
                    <el-input v-model="designQuery.code" placeholder="请输入流程编码" clearable size="small" @keyup.enter.native="handleDesignQuery" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" icon="el-icon-search" size="mini" @click="handleDesignQuery">搜索</el-button>
                    <el-button icon="el-icon-refresh" size="mini" @click="resetDesignQuery">重置</el-button>
                  </el-form-item>
                </el-form>
                <el-row :gutter="10" class="mb8">
                  <el-col :span="1.5">
                    <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAddDesign">新增流程</el-button>
                  </el-col>
                  <right-toolbar :showSearch.sync="showSearch" @queryTable="getDesignList"></right-toolbar>
                </el-row>
              </div>

              <div v-if="activeGroup" class="current-group-tag">
                <el-tag closable @close="handleGroupChange('')" type="info" effect="plain">
                  {{ activeGroupLabel }}
                </el-tag>
              </div>

              <el-table v-loading="designLoading" :data="designList" stripe class="design-table">
                <el-table-column label="流程名称" align="center" min-width="140">
                  <template slot-scope="scope">
                    <div class="table-name-cell">
                      <div class="table-icon" :style="{ background: scope.row.iconColor || '#409EFF' }">
                        <i :class="getIconClass(scope.row.icon)"></i>
                      </div>
                      <span>{{ scope.row.name }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="流程编码" align="center" prop="code" min-width="120" />
                <el-table-column label="版本" align="center" prop="version" width="80">
                  <template slot-scope="scope">
                    <span class="version-tag">v{{ scope.row.version || 1 }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="状态" align="center" prop="enable" width="80">
                  <template slot-scope="scope">
                    <span :class="['status-dot', scope.row.enable === 1 ? 'status-dot--active' : 'status-dot--inactive']"></span>
                    {{ scope.row.enable === 1 ? '启用' : '禁用' }}
                  </template>
                </el-table-column>
                <el-table-column label="分组" align="center" prop="groupId" width="100">
                  <template slot-scope="scope">
                    <el-tag v-if="scope.row.groupId" size="mini" effect="plain" type="info">{{ scope.row.groupId }}</el-tag>
                    <span v-else class="text-muted">—</span>
                  </template>
                </el-table-column>
                <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
                <el-table-column label="操作" align="center" width="260" class-name="small-padding fixed-width">
                  <template slot-scope="scope">
                    <el-button size="mini" type="text" icon="el-icon-edit" @click="handleEditDesign(scope.row)">编辑</el-button>
                    <el-button size="mini" type="text" icon="el-icon-s-promotion" @click="handleDeployDesign(scope.row)">部署</el-button>
                    <el-button size="mini" type="text" icon="el-icon-delete" class="btn-danger" @click="handleDeleteDesign(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>

              <pagination v-show="designTotal > 0" :total="designTotal" :page.sync="designQuery.pageNum" :limit.sync="designQuery.pageSize" @pagination="getDesignList" />
            </div>
          </div>
        </div>
      </el-tab-pane>

      <!-- ==================== Tab 2: 流程数据 ==================== -->
      <el-tab-pane label="流程数据" name="data">
        <el-row :gutter="20" style="margin-bottom: 20px;">
          <el-col :span="6">
            <div class="stat-card stat-card--blue">
              <div class="stat-icon-wrap"><i class="el-icon-loading"></i></div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.running || 0 }}</div>
                <div class="stat-label">运行中流程</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card stat-card--green">
              <div class="stat-icon-wrap"><i class="el-icon-circle-check"></i></div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.completed || 0 }}</div>
                <div class="stat-label">已完成流程</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card stat-card--orange">
              <div class="stat-icon-wrap"><i class="el-icon-bell"></i></div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.pendingTasks || 0 }}</div>
                <div class="stat-label">待办任务</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card stat-card--purple">
              <div class="stat-icon-wrap"><i class="el-icon-time"></i></div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.avgApprovalHours || 0 }}<span class="stat-unit">h</span></div>
                <div class="stat-label">平均审批时长</div>
              </div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-bottom: 20px;">
          <el-col :span="14">
            <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-card-header"><span class="chart-title">近7天流程趋势</span></div>
              <div ref="trendChart" style="height: 320px;"></div>
            </el-card>
          </el-col>
          <el-col :span="10">
            <el-card shadow="hover" class="chart-card">
              <div slot="header" class="chart-card-header"><span class="chart-title">待办任务排行榜</span></div>
              <el-table :data="ranking" style="width: 100%" size="small" class="ranking-table">
                <el-table-column type="index" label="排名" width="60" align="center">
                  <template slot-scope="scope">
                    <span :class="['rank-badge', scope.$index < 3 ? 'rank-badge--top' : '']">{{ scope.$index + 1 }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="assignee" label="审批人" />
                <el-table-column prop="count" label="待办数" align="center">
                  <template slot-scope="scope"><span class="count-num">{{ scope.row.count }}</span></template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>

        <!-- 流程实例列表 -->
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-card-header"><span class="chart-title">流程实例列表</span></div>
          <el-form :model="instanceQuery" :inline="true" size="small" style="margin-bottom: 12px;">
            <el-form-item label="流程名称">
              <el-input v-model="instanceQuery.processName" placeholder="请输入" clearable style="width: 140px" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="instanceQuery.status" placeholder="全部" clearable style="width: 120px">
                <el-option label="运行中" value="running" />
                <el-option label="已完成" value="completed" />
              </el-select>
            </el-form-item>
            <el-form-item label="发起人">
              <el-input v-model="instanceQuery.starterName" placeholder="请输入" clearable style="width: 120px" />
            </el-form-item>
            <el-form-item label="发起时间">
              <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="yyyy-MM-dd" style="width: 240px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="handleInstanceQuery">搜索</el-button>
              <el-button icon="el-icon-refresh" @click="resetInstanceQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table v-loading="instanceLoading" :data="instanceList" stripe size="small">
            <el-table-column label="流程名称" prop="processName" min-width="120" />
            <el-table-column label="发起人" prop="starterName" width="100" />
            <el-table-column label="状态" width="90" align="center">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 'running' ? '' : 'success'" size="small">
                  {{ scope.row.status === 'running' ? '运行中' : '已完成' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="发起时间" prop="startTime" width="160" />
            <el-table-column label="完成时间" width="160">
              <template slot-scope="scope">{{ scope.row.endTime || '—' }}</template>
            </el-table-column>
            <el-table-column label="当前节点" min-width="120">
              <template slot-scope="scope">{{ scope.row.currentTaskName || '—' }}</template>
            </el-table-column>
            <el-table-column label="当前审批人" width="100">
              <template slot-scope="scope">{{ scope.row.currentAssignee || '—' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="scope">
                <el-button size="mini" type="text" icon="el-icon-view" @click="handleViewTimeline(scope.row)">时间线</el-button>
              </template>
            </el-table-column>
          </el-table>

          <pagination v-show="instanceTotal > 0" :total="instanceTotal" :page.sync="instanceQuery.pageNum" :limit.sync="instanceQuery.pageSize" @pagination="getInstanceList" />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 新建/编辑模型全屏弹窗 -->
    <el-dialog :visible.sync="modelVisible" fullscreen :close-on-click-modal="false" :destroy-on-close="true" :show-close="false" append-to-body>
      <model-create v-if="modelVisible" :editId="editId" @back="handleModelBack" />
    </el-dialog>

    <!-- 审批时间线弹窗 -->
    <el-dialog title="审批时间线" :visible.sync="timelineOpen" width="650px" append-to-body>
      <div v-loading="timelineLoading">
        <el-descriptions v-if="timelineData.processName" :column="2" border size="small" style="margin-bottom: 16px;">
          <el-descriptions-item label="流程名称">{{ timelineData.processName }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="timelineData.status === 'running' ? '' : 'success'" size="small">
              {{ timelineData.status === 'running' ? '运行中' : '已完成' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="发起时间">{{ timelineData.startTime }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ timelineData.endTime || '—' }}</el-descriptions-item>
        </el-descriptions>
        <el-timeline>
          <el-timeline-item
            v-for="(node, index) in (timelineData.nodes || [])"
            :key="index"
            :timestamp="node.startTime"
            :type="timelineNodeType(node)"
            :hollow="node.status === 'pending'"
            placement="top"
          >
            <div>
              <strong>{{ node.nodeName }}</strong>
              <span v-if="node.assigneeName" style="margin-left: 8px; color: #909399;">{{ node.assigneeName }}</span>
            </div>
            <div v-if="node.endTime" style="font-size: 12px; color: #909399;">完成: {{ node.endTime }}</div>
            <div v-if="node.comment" style="margin-top: 4px; color: #606266;">
              <el-tag size="mini" :type="actionTagType(node.action)">{{ actionText(node.action) }}</el-tag>
              {{ node.comment }}
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listDesign, deployDesign, delDesign } from '@/api/activiti/flowDesign'
import { getDashboardStats, getTaskRanking, getTrend } from '@/api/activiti/dashboard'
import { listAllInstances, getTimeline } from '@/api/activiti/processInstance'
import ModelCreate from '@/views/flow/model-create.vue'
import echarts from 'echarts'

export default {
  name: 'FlowDashboard',
  components: { ModelCreate },
  data() {
    return {
      activeTab: 'model',

      // === Tab 1: 流程模型 ===
      designLoading: true,
      showSearch: true,
      designTotal: 0,
      designList: [],
      designQuery: { pageNum: 1, pageSize: 10, name: undefined, code: undefined, groupId: undefined },
      modelVisible: false,
      editId: null,
      activeGroup: '',
      groupList: [],
      allDesigns: [],
      allDesignTotal: 0,

      // === Tab 2: 流程数据 ===
      stats: {},
      ranking: [],
      trendData: [],
      chart: null,

      // 流程实例列表
      instanceLoading: false,
      instanceList: [],
      instanceTotal: 0,
      instanceQuery: { processName: '', status: '', starterName: '', pageNum: 1, pageSize: 10 },
      dateRange: [],

      // 时间线
      timelineOpen: false,
      timelineLoading: false,
      timelineData: {}
    }
  },
  computed: {
    activeGroupLabel() {
      const found = this.groupList.find(g => g.value === this.activeGroup)
      return found ? found.label : this.activeGroup
    }
  },
  created() {
    this.loadGroups()
    this.getDesignList()
  },
  beforeDestroy() {
    this.disposeChart()
  },
  methods: {
    // ========== Tab 切换 ==========
    handleTabClick(tab) {
      if (tab.name === 'data') {
        this.loadDashboardData()
        this.getInstanceList()
      } else if (tab.name === 'model') {
        this.disposeChart()
      }
    },

    // ========== Tab 1: 流程模型 ==========
    loadGroups() {
      this.getDicts('flow_group').then(res => {
        const seen = new Set()
        this.groupList = (res.data || []).filter(item => {
          if (seen.has(item.dictValue)) return false
          seen.add(item.dictValue)
          return true
        }).map(item => ({ value: item.dictValue, label: item.dictLabel }))
      }).catch(() => { this.groupList = [] })
    },
    getGroupCount(groupId) {
      if (!this.allDesigns.length) return 0
      return this.allDesigns.filter(d => d.groupId === groupId).length
    },
    getDesignList() {
      this.designLoading = true
      // 确保 allDesigns 已加载，用于侧边栏计数
      if (this.allDesigns.length === 0) {
        listDesign({ pageNum: 1, pageSize: 9999 }).then(res => {
          this.allDesigns = res.rows || []
          this.allDesignTotal = res.total || this.allDesigns.length
        })
      }
      listDesign(this.designQuery).then(response => {
        this.designList = response.rows
        this.designTotal = response.total
        this.designLoading = false
      })
    },
    handleDesignQuery() { this.designQuery.pageNum = 1; this.getDesignList() },
    resetDesignQuery() { this.resetForm('designQueryForm'); this.activeGroup = ''; this.designQuery.groupId = undefined; this.handleDesignQuery() },
    handleGroupChange(key) {
      this.activeGroup = key
      this.designQuery.groupId = key || undefined
      this.designQuery.pageNum = 1
      this.getDesignList()
    },
    handleAddDesign() { this.editId = null; this.modelVisible = true },
    handleEditDesign(row) { this.editId = row.id; this.modelVisible = true },
    handleDeployDesign(row) {
      this.$confirm('确认部署流程"' + row.name + '"到Activiti引擎？', '提示', {
        confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
      }).then(() => {
        deployDesign(row.id).then(response => {
          if (response.code === 200) this.msgSuccess('部署成功')
          else this.msgError(response.msg)
        })
      }).catch(() => {})
    },
    handleDeleteDesign(row) {
      this.$confirm('确认删除流程设计"' + row.name + '"？', '提示', {
        confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
      }).then(() => {
        delDesign(row.id).then(() => { this.getDesignList(); this.msgSuccess('删除成功') })
      }).catch(() => {})
    },
    handleModelBack() { this.modelVisible = false; this.editId = null; this.allDesigns = []; this.getDesignList() },
    getIconClass(icon) {
      if (!icon) return 'el-icon-document'
      if (icon.startsWith('el-icon-')) return icon
      return 'el-icon-document'
    },

    // ========== Tab 2: 流程数据 ==========
    loadDashboardData() {
      getDashboardStats().then(res => { this.stats = res.data || {} }).catch(() => {})
      getTaskRanking().then(res => { this.ranking = res.data || [] }).catch(() => {})
      getTrend().then(res => {
        this.trendData = res.data || []
        this.$nextTick(() => this.renderChart())
      }).catch(() => {})
    },
    renderChart() {
      if (!this.$refs.trendChart) return
      if (this.chart) this.chart.dispose()
      this.chart = echarts.init(this.$refs.trendChart)
      const dates = this.trendData.map(d => d.date)
      const started = this.trendData.map(d => d.started)
      const finished = this.trendData.map(d => d.finished)
      this.chart.setOption({
        tooltip: { trigger: 'axis', backgroundColor: '#fff', borderColor: '#f0f0f0', borderWidth: 1, textStyle: { color: '#333' } },
        legend: { data: ['发起', '完成'], bottom: 0, icon: 'roundRect', itemWidth: 12, itemHeight: 3, textStyle: { color: '#909399' } },
        grid: { left: '3%', right: '4%', top: '8%', bottom: '12%', containLabel: true },
        xAxis: { type: 'category', data: dates, axisLine: { lineStyle: { color: '#e4e7ed' } }, axisTick: { show: false }, axisLabel: { color: '#909399' } },
        yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#f5f5f5', type: 'dashed' } }, axisLabel: { color: '#909399' } },
        series: [
          { name: '发起', type: 'line', data: started, smooth: true, symbol: 'circle', symbolSize: 6, lineStyle: { width: 3, color: '#1890ff' }, itemStyle: { color: '#1890ff', borderWidth: 2, borderColor: '#fff' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(24,144,255,0.15)' }, { offset: 1, color: 'rgba(24,144,255,0)' }] } } },
          { name: '完成', type: 'line', data: finished, smooth: true, symbol: 'circle', symbolSize: 6, lineStyle: { width: 3, color: '#52c41a' }, itemStyle: { color: '#52c41a', borderWidth: 2, borderColor: '#fff' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(82,196,26,0.15)' }, { offset: 1, color: 'rgba(82,196,26,0)' }] } } }
        ]
      })
    },
    disposeChart() {
      if (this.chart) { this.chart.dispose(); this.chart = null }
    },

    // 流程实例列表
    getInstanceList() {
      this.instanceLoading = true
      const params = {
        processName: this.instanceQuery.processName || undefined,
        status: this.instanceQuery.status || undefined,
        starterName: this.instanceQuery.starterName || undefined,
        beginTime: this.dateRange && this.dateRange[0] || undefined,
        endTime: this.dateRange && this.dateRange[1] || undefined,
        pageNum: this.instanceQuery.pageNum,
        pageSize: this.instanceQuery.pageSize
      }
      listAllInstances(params).then(res => {
        this.instanceList = res.rows || []
        this.instanceTotal = res.total || 0
      }).finally(() => { this.instanceLoading = false })
    },
    handleInstanceQuery() { this.instanceQuery.pageNum = 1; this.getInstanceList() },
    resetInstanceQuery() {
      this.instanceQuery = { processName: '', status: '', starterName: '', pageNum: 1, pageSize: 10 }
      this.dateRange = []
      this.getInstanceList()
    },

    // 时间线
    handleViewTimeline(row) {
      this.timelineOpen = true
      this.timelineLoading = true
      this.timelineData = {}
      getTimeline(row.processInstanceId).then(res => {
        this.timelineData = res.data || {}
      }).finally(() => { this.timelineLoading = false })
    },
    timelineNodeType(node) {
      if (node.status === 'pending') return 'primary'
      if (node.action === 'REJECT') return 'danger'
      return 'success'
    },
    actionTagType(action) {
      return { APPROVE: 'success', REJECT: 'danger', TRANSFER: 'warning' }[action] || 'info'
    },
    actionText(action) {
      return { APPROVE: '通过', REJECT: '退回', TRANSFER: '转办' }[action] || '审批'
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  background: #f0f2f5;
  padding: 0 16px 16px;
}

/* 流程模型 Tab */
.design-container {
  display: flex;
  height: calc(100vh - 140px);
  background: transparent;
}
.design-sidebar {
  width: 200px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  border-radius: 10px 0 0 10px;
  box-shadow: 0 1px 6px rgba(0,0,0,0.06);
}
.sidebar-header {
  padding: 18px 16px 14px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 6px;
}
.sidebar-header i { color: #409EFF; font-size: 16px; }
.sidebar-menu { padding: 6px 0; flex: 1; overflow-y: auto; }
.menu-item {
  display: flex;
  align-items: center;
  padding: 11px 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #606266;
  font-size: 13px;
  position: relative;
  margin: 2px 6px;
  border-radius: 6px;
}
.menu-item i { font-size: 15px; margin-right: 8px; width: 15px; text-align: center; color: #909399; }
.menu-item:hover { background: #f5f7fa; color: #303133; }
.menu-item--active { background: #ecf5ff; color: #409EFF; font-weight: 500; }
.menu-item--active i { color: #409EFF; }
.menu-label { flex: 1; }
.menu-count { font-size: 11px; color: #909399; background: #f0f2f5; padding: 1px 7px; border-radius: 10px; line-height: 1.4; }
.menu-item--active .menu-count { background: #d9ecff; color: #409EFF; }

.design-main { flex: 1; overflow-y: auto; }
.design-content { padding: 16px 20px; background: #fff; border-radius: 0 10px 10px 10px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
.search-section { margin-bottom: 12px; }
.current-group-tag { margin-bottom: 10px; }
.design-table { border-radius: 8px; overflow: hidden; }
.table-name-cell { display: flex; align-items: center; justify-content: center; gap: 8px; }
.table-icon { width: 28px; height: 28px; border-radius: 6px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.table-icon i { font-size: 14px; color: #fff; }
.version-tag { font-size: 12px; color: #909399; background: #f5f7fa; padding: 2px 8px; border-radius: 4px; }
.status-dot { display: inline-block; width: 6px; height: 6px; border-radius: 50%; margin-right: 4px; vertical-align: middle; }
.status-dot--active { background: #67c23a; box-shadow: 0 0 4px rgba(103,194,58,0.4); }
.status-dot--inactive { background: #f56c6c; box-shadow: 0 0 4px rgba(245,108,108,0.4); }
.text-muted { color: #c0c4cc; }
.btn-danger { color: #f56c6c !important; }

/* 统计卡片 */
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px 18px;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 1px 6px rgba(0,0,0,0.06);
  cursor: pointer;
  transition: all 0.3s ease;
}
.stat-card:hover { transform: translateY(-3px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); }
.stat-icon-wrap {
  width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; margin-right: 14px;
}
.stat-icon-wrap i { font-size: 22px; color: #fff; }
.stat-card--blue .stat-icon-wrap { background: linear-gradient(135deg, #1890ff, #40a9ff); }
.stat-card--green .stat-icon-wrap { background: linear-gradient(135deg, #52c41a, #73d13d); }
.stat-card--orange .stat-icon-wrap { background: linear-gradient(135deg, #faad14, #ffc53d); }
.stat-card--purple .stat-icon-wrap { background: linear-gradient(135deg, #722ed1, #9254de); }
.stat-info { flex: 1; }
.stat-value { font-size: 26px; font-weight: 700; color: #303133; line-height: 1; font-variant-numeric: tabular-nums; }
.stat-unit { font-size: 13px; font-weight: 400; color: #909399; margin-left: 2px; }
.stat-label { font-size: 12px; color: #909399; margin-top: 5px; }

/* 图表卡片 */
.chart-card { border-radius: 10px; border: none; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
.chart-card-header { display: flex; align-items: center; }
.chart-title { font-size: 14px; font-weight: 600; color: #303133; }

/* 排行榜 */
.ranking-table { margin-top: -8px; }
.rank-badge {
  display: inline-block; width: 20px; height: 20px; line-height: 20px;
  text-align: center; border-radius: 6px; font-size: 11px; font-weight: 600;
  color: #909399; background: #f5f5f5;
}
.rank-badge--top { color: #fff; background: linear-gradient(135deg, #1890ff, #40a9ff); }
.count-num { font-weight: 600; color: #303133; }
</style>
