<template>
  <div class="app-container">
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" style="color: #1890FF;">{{ stats.running || 0 }}</div>
            <div class="stat-label">运行中流程</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" style="color: #52C41A;">{{ stats.completed || 0 }}</div>
            <div class="stat-label">已完成流程</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" style="color: #FAAD14;">{{ stats.pendingTasks || 0 }}</div>
            <div class="stat-label">待办任务</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value" style="color: #722ED1;">{{ stats.avgApprovalHours || 0 }}h</div>
            <div class="stat-label">平均审批时长</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="14">
        <el-card shadow="hover">
          <div slot="header">近7天流程趋势</div>
          <div ref="trendChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="hover">
          <div slot="header">待办任务排行榜</div>
          <el-table :data="ranking" style="width: 100%" size="small">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="assignee" label="审批人ID" />
            <el-table-column prop="count" label="待办数" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getDashboardStats, getTaskRanking, getTrend } from '@/api/activiti/dashboard'
import echarts from 'echarts'

export default {
  name: 'FlowDashboard',
  data() {
    return {
      stats: {},
      ranking: [],
      trendData: [],
      chart: null
    }
  },
  created() {
    this.loadData()
  },
  beforeDestroy() {
    if (this.chart) this.chart.dispose()
  },
  methods: {
    loadData() {
      getDashboardStats().then(res => { this.stats = res.data || {} }).catch(() => {})
      getTaskRanking().then(res => { this.ranking = res.data || [] }).catch(() => {})
      getTrend().then(res => {
        this.trendData = res.data || []
        this.$nextTick(() => this.renderChart())
      }).catch(() => {})
    },
    renderChart() {
      if (!this.$refs.trendChart) return
      this.chart = echarts.init(this.$refs.trendChart)
      const dates = this.trendData.map(d => d.date)
      const started = this.trendData.map(d => d.started)
      const finished = this.trendData.map(d => d.finished)
      this.chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['发起', '完成'] },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: dates },
        yAxis: { type: 'value', minInterval: 1 },
        series: [
          { name: '发起', type: 'line', data: started, smooth: true, itemStyle: { color: '#1890FF' } },
          { name: '完成', type: 'line', data: finished, smooth: true, itemStyle: { color: '#52C41A' } }
        ]
      })
    }
  }
}
</script>

<style scoped>
.stat-card { text-align: center; padding: 10px 0; }
.stat-value { font-size: 32px; font-weight: bold; }
.stat-label { font-size: 14px; color: #999; margin-top: 8px; }
</style>
