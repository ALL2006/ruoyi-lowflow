<template>
  <div class="app-container dashboard-container">
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <div class="stat-card stat-card--blue">
          <div class="stat-icon-wrap">
            <i class="el-icon-loading"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.running || 0 }}</div>
            <div class="stat-label">运行中流程</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--green">
          <div class="stat-icon-wrap">
            <i class="el-icon-circle-check"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.completed || 0 }}</div>
            <div class="stat-label">已完成流程</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--orange">
          <div class="stat-icon-wrap">
            <i class="el-icon-bell"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pendingTasks || 0 }}</div>
            <div class="stat-label">待办任务</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--purple">
          <div class="stat-icon-wrap">
            <i class="el-icon-time"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.avgApprovalHours || 0 }}<span class="stat-unit">h</span></div>
            <div class="stat-label">平均审批时长</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="14">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-card-header">
            <span class="chart-title">近7天流程趋势</span>
          </div>
          <div ref="trendChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="chart-card-header">
            <span class="chart-title">待办任务排行榜</span>
          </div>
          <el-table :data="ranking" style="width: 100%" size="small" class="ranking-table">
            <el-table-column type="index" label="排名" width="60" align="center">
              <template slot-scope="scope">
                <span :class="['rank-badge', scope.$index < 3 ? 'rank-badge--top' : '']">{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="assignee" label="审批人" />
            <el-table-column prop="count" label="待办数" align="center">
              <template slot-scope="scope">
                <span class="count-num">{{ scope.row.count }}</span>
              </template>
            </el-table-column>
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
        tooltip: {
          trigger: 'axis',
          backgroundColor: '#fff',
          borderColor: '#f0f0f0',
          borderWidth: 1,
          textStyle: { color: '#333' },
          boxShadow: '0 4px 12px rgba(0,0,0,0.08)'
        },
        legend: {
          data: ['发起', '完成'],
          bottom: 0,
          icon: 'roundRect',
          itemWidth: 12,
          itemHeight: 3,
          textStyle: { color: '#909399' }
        },
        grid: { left: '3%', right: '4%', top: '8%', bottom: '12%', containLabel: true },
        xAxis: {
          type: 'category',
          data: dates,
          axisLine: { lineStyle: { color: '#e4e7ed' } },
          axisTick: { show: false },
          axisLabel: { color: '#909399' }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#f5f5f5', type: 'dashed' } },
          axisLabel: { color: '#909399' }
        },
        series: [
          {
            name: '发起',
            type: 'line',
            data: started,
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: { width: 3, color: '#1890ff' },
            itemStyle: { color: '#1890ff', borderWidth: 2, borderColor: '#fff' },
            areaStyle: {
              color: {
                type: 'linear',
                x: 0, y: 0, x2: 0, y2: 1,
                colorStops: [
                  { offset: 0, color: 'rgba(24,144,255,0.15)' },
                  { offset: 1, color: 'rgba(24,144,255,0)' }
                ]
              }
            }
          },
          {
            name: '完成',
            type: 'line',
            data: finished,
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: { width: 3, color: '#52c41a' },
            itemStyle: { color: '#52c41a', borderWidth: 2, borderColor: '#fff' },
            areaStyle: {
              color: {
                type: 'linear',
                x: 0, y: 0, x2: 0, y2: 1,
                colorStops: [
                  { offset: 0, color: 'rgba(82,196,26,0.15)' },
                  { offset: 1, color: 'rgba(82,196,26,0)' }
                ]
              }
            }
          }
        ]
      })
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  background: #f0f2f5;
}

/* 统计卡片 */
.stat-card {
  display: flex;
  align-items: center;
  padding: 22px 20px;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
}
.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrap {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-right: 16px;
}
.stat-icon-wrap i {
  font-size: 24px;
  color: #fff;
}

.stat-card--blue .stat-icon-wrap { background: linear-gradient(135deg, #1890ff, #40a9ff); }
.stat-card--green .stat-icon-wrap { background: linear-gradient(135deg, #52c41a, #73d13d); }
.stat-card--orange .stat-icon-wrap { background: linear-gradient(135deg, #faad14, #ffc53d); }
.stat-card--purple .stat-icon-wrap { background: linear-gradient(135deg, #722ed1, #9254de); }

.stat-info {
  flex: 1;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}
.stat-unit {
  font-size: 14px;
  font-weight: 400;
  color: #909399;
  margin-left: 2px;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 6px;
}

/* 图表卡片 */
.chart-card {
  border-radius: 10px;
  border: none;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
}
.chart-card-header {
  display: flex;
  align-items: center;
}
.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

/* 排行榜 */
.ranking-table {
  margin-top: -8px;
}
.rank-badge {
  display: inline-block;
  width: 22px;
  height: 22px;
  line-height: 22px;
  text-align: center;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #909399;
  background: #f5f5f5;
}
.rank-badge--top {
  color: #fff;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
}
.count-num {
  font-weight: 600;
  color: #303133;
}
</style>
