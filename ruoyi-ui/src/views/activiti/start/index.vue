<template>
  <div class="app-container">
    <!-- 阶段1：选择流程 -->
    <template v-if="phase === 'select'">
      <div class="filter-container">
        <el-input
          v-model="searchName"
          placeholder="搜索流程名称"
          prefix-icon="el-icon-search"
          clearable
          style="width: 300px; margin-bottom: 15px"
        />
      </div>
      <div class="process-grid" v-loading="loading">
        <el-card shadow="hover" class="process-card" v-for="item in filteredList" :key="item.designId" @click.native="handleSelect(item)">
          <div class="card-body">
            <div class="card-icon" :style="{ background: item.iconColor || '#1890FF' }">
              <i :class="getIconClass(item.icon)"></i>
            </div>
            <div class="card-info">
              <div class="card-title">{{ item.processName }}</div>
              <div class="card-desc" v-if="item.remark">{{ item.remark }}</div>
              <div class="card-meta">
                <span v-if="item.groupId" class="card-group">{{ item.groupId }}</span>
                <span class="card-version">v{{ item.version || 1 }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
      <el-empty v-if="!loading && filteredList.length === 0" description="暂无可发起的流程"></el-empty>
    </template>

    <!-- 阶段2：填写表单 -->
    <template v-if="phase === 'fill'">
      <div class="fill-header">
        <el-page-header @back="handleBack" :content="selectedProcess.processName"></el-page-header>
      </div>
      <el-card class="fill-card" style="margin-top: 15px">
        <form-renderer
          v-if="selectedProcess.formJson"
          ref="formRenderer"
          :formJson="selectedProcess.formJson"
          :mode="'fill'"
        />
        <el-empty v-else description="该流程未配置表单"></el-empty>
      </el-card>
      <div class="fill-footer">
        <el-button @click="handleBack">返 回</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提 交</el-button>
      </div>
    </template>
  </div>
</template>

<script>
import { listDeployableProcesses, startProcess } from '@/api/activiti/processStart'
import FormRenderer from '@/components/FormRenderer'

export default {
  name: 'ProcessStart',
  components: { FormRenderer },
  data() {
    return {
      phase: 'select',
      processList: [],
      selectedProcess: null,
      searchName: '',
      loading: false,
      submitting: false
    }
  },
  computed: {
    filteredList() {
      if (!this.searchName) return this.processList
      const keyword = this.searchName.toLowerCase()
      return this.processList.filter(p => p.processName.toLowerCase().includes(keyword))
    }
  },
  created() {
    this.loadProcesses()
  },
  methods: {
    loadProcesses() {
      this.loading = true
      listDeployableProcesses().then(res => {
        this.processList = res.data || []
      }).finally(() => {
        this.loading = false
      })
    },
    handleSelect(process) {
      this.selectedProcess = process
      this.phase = 'fill'
    },
    handleBack() {
      this.phase = 'select'
      this.selectedProcess = null
    },
    handleSubmit() {
      if (!this.selectedProcess.formJson) {
        this.$message.warning('该流程未配置表单，无法提交')
        return
      }
      this.$refs.formRenderer.validate().then(() => {
        const formData = this.$refs.formRenderer.getFormData()
        this.submitting = true
        startProcess({
          processDefinitionKey: this.selectedProcess.processDefinitionKey,
          processName: this.selectedProcess.processName,
          formData: formData
        }).then(res => {
          this.$message.success('流程发起成功')
          this.phase = 'select'
          this.selectedProcess = null
        }).catch(() => {
          this.$message.error('流程发起失败')
        }).finally(() => {
          this.submitting = false
        })
      }).catch(() => {
        this.$message.warning('请完善表单信息')
      })
    },
    getIconClass(icon) {
      if (!icon) return 'el-icon-document'
      if (icon.startsWith('el-icon-')) return icon
      return 'el-icon-document'
    }
  }
}
</script>

<style scoped>
.process-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-start;
}
.process-card {
  width: calc(25% - 12px);
  cursor: pointer;
  transition: all 0.3s;
  box-sizing: border-box;
}
@media (max-width: 1200px) {
  .process-card { width: calc(33.333% - 11px); }
}
@media (max-width: 768px) {
  .process-card { width: calc(50% - 8px); }
}
@media (max-width: 576px) {
  .process-card { width: 100%; }
}
.process-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}
.card-body {
  display: flex;
  align-items: center;
}
.card-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.card-icon i {
  font-size: 24px;
  color: #fff;
}
.card-info {
  margin-left: 14px;
  flex: 1;
  min-width: 0;
}
.card-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.card-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.card-meta {
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.card-group {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 3px;
  background: #ecf5ff;
  color: #409eff;
}
.card-version {
  font-size: 11px;
  color: #c0c4cc;
}
.fill-header {
  padding: 5px 0;
}
.fill-footer {
  margin-top: 20px;
  text-align: center;
  padding-bottom: 20px;
}
</style>
