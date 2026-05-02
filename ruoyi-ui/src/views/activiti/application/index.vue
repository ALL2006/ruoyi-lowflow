<template>
  <div class="app-container application-container">
    <!-- 搜索栏 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="流程名称" prop="processName">
        <el-input v-model="queryParams.processName" placeholder="请输入流程名称" clearable size="small" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable size="small">
          <el-option label="进行中" value="running" />
          <el-option label="已完成" value="completed" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="applicationList">
      <el-table-column label="流程名称" align="center" prop="processName" min-width="120" />
      <el-table-column label="发起时间" align="center" prop="startTime" width="160" />
      <el-table-column label="状态" align="center" width="100">
        <template slot-scope="scope">
          <el-tag :type="statusTagType(scope.row.status)" size="small">{{ statusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前节点" align="center" prop="currentTaskName" min-width="120">
        <template slot-scope="scope">
          <span>{{ scope.row.currentTaskName || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="完成时间" align="center" prop="endTime" width="160">
        <template slot-scope="scope">
          <span>{{ scope.row.endTime || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="150">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 详情对话框 -->
    <el-dialog title="申请详情" :visible.sync="detailOpen" v-if="detailOpen" width="700px" append-to-body>
      <div v-loading="detailLoading">
        <h4 style="margin-top: 0">{{ detailData.processName }}</h4>
        <el-descriptions :column="2" border size="small" style="margin-bottom: 15px">
          <el-descriptions-item label="发起时间">{{ detailData.startTime }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagType(detailData.status)" size="small">{{ statusText(detailData.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前节点">{{ detailData.currentTaskName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ detailData.endTime || '—' }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">申请表单</el-divider>
        <form-renderer
          v-if="detailFormJson"
          ref="detailFormRenderer"
          :formJson="detailFormJson"
          :formData="detailFormData"
          mode="readonly"
        />
        <el-empty v-else description="暂无表单数据"></el-empty>
      </div>
      <div slot="footer">
        <el-button @click="detailOpen = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { myApplications, getProcessFormData } from '@/api/activiti/processStart'
import FormRenderer from '@/components/FormRenderer'

export default {
  name: 'MyApplication',
  components: { FormRenderer },
  data() {
    return {
      loading: false,
      showSearch: true,
      applicationList: [],
      queryParams: {
        processName: '',
        status: ''
      },
      // 详情
      detailOpen: false,
      detailLoading: false,
      detailData: {},
      detailFormJson: '',
      detailFormData: {}
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      myApplications(this.queryParams).then(res => {
        this.applicationList = res.data || []
      }).finally(() => {
        this.loading = false
      })
    },
    handleQuery() {
      this.getList()
    },
    resetQuery() {
      this.queryParams = { processName: '', status: '' }
      this.getList()
    },
    statusText(status) {
      const map = { running: '进行中', completed: '已完成', terminated: '已终止' }
      return map[status] || status
    },
    statusTagType(status) {
      const map = { running: '', completed: 'success', terminated: 'danger' }
      return map[status] || 'info'
    },
    handleDetail(row) {
      this.detailData = row
      this.detailFormJson = ''
      this.detailFormData = {}
      this.detailOpen = true
      this.detailLoading = true

      getProcessFormData(row.businessKey).then(res => {
        if (res.data) {
          this.detailFormJson = res.data.formJson || ''
          this.detailFormData = this.buildFormDataMap(res.data.formData)
        }
      }).finally(() => {
        this.detailLoading = false
      })
    },
    buildFormDataMap(formDataList) {
      if (!formDataList || !Array.isArray(formDataList)) return {}
      const map = {}
      formDataList.forEach(item => {
        if (item.controlId) {
          map[item.controlId] = item.controlValue
        }
      })
      return map
    }
  }
}
</script>

<style scoped>
.application-container {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
}
</style>
