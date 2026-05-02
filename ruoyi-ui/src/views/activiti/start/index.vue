<template>
  <div class="app-container start-container">
    <!-- 阶段1：选择流程 -->
    <template v-if="phase === 'select'">
      <div class="search-bar">
        <el-input
          v-model="searchName"
          placeholder="搜索流程名称"
          prefix-icon="el-icon-search"
          clearable
          size="medium"
        />
      </div>
      <div v-loading="loading" class="process-list">
        <div v-for="group in groupedProcesses" :key="group.name" class="process-group">
          <div class="group-header">
            <div class="group-indicator"></div>
            <span class="group-title">{{ group.name }}</span>
            <span class="group-count">{{ group.list.length }} 个流程</span>
          </div>
          <div class="process-grid">
            <div class="process-card" v-for="item in group.list" :key="item.designId" @click="handleSelect(item)">
              <div class="card-icon" :style="{ background: getColorGradient(item.iconColor || '#409EFF') }">
                <i :class="getIconClass(item.icon)"></i>
              </div>
              <div class="card-info">
                <div class="card-title">{{ item.processName }}</div>
                <div class="card-desc" v-if="item.remark">{{ item.remark }}</div>
                <div class="card-footer">
                  <span class="card-version">v{{ item.version || 1 }}</span>
                  <i class="el-icon-right card-arrow"></i>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div v-if="!loading && filteredList.length === 0" class="empty-state">
          <i class="el-icon-folder-opened"></i>
          <p>暂无可发起的流程</p>
        </div>
      </div>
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
    },
    groupedProcesses() {
      const groups = {}
      const groupOrder = []
      this.filteredList.forEach(p => {
        const groupName = p.groupId || '未分组'
        if (!groups[groupName]) {
          groups[groupName] = { name: groupName, list: [] }
          groupOrder.push(groupName)
        }
        groups[groupName].list.push(p)
      })
      return groupOrder.map(name => groups[name])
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
    },
    getColorGradient(color) {
      return `linear-gradient(135deg, ${color}, ${this.adjustColor(color, -30)})`
    },
    adjustColor(hex, amount) {
      let color = hex.replace('#', '')
      if (color.length === 3) color = color[0]+color[0]+color[1]+color[1]+color[2]+color[2]
      const num = parseInt(color, 16)
      let r = Math.min(255, Math.max(0, (num >> 16) + amount))
      let g = Math.min(255, Math.max(0, ((num >> 8) & 0x00FF) + amount))
      let b = Math.min(255, Math.max(0, (num & 0x0000FF) + amount))
      return '#' + (0x1000000 + r * 0x10000 + g * 0x100 + b).toString(16).slice(1)
    }
  }
}
</script>

<style scoped>
.start-container {
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
  padding: 0;
}

/* 搜索栏 */
.search-bar {
  background: #fff;
  padding: 20px 24px 16px;
  border-bottom: 1px solid #f0f0f0;
}
.search-bar .el-input {
  max-width: 360px;
}
.search-bar .el-input >>> .el-input__inner {
  border-radius: 8px;
  border-color: #e4e7ed;
  background: #f5f7fa;
}
.search-bar .el-input >>> .el-input__inner:focus {
  background: #fff;
  border-color: #409EFF;
}

/* 流程列表 */
.process-list {
  padding: 20px 24px;
}
.process-group {
  margin-bottom: 28px;
}
.group-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  gap: 10px;
}
.group-indicator {
  width: 3px;
  height: 18px;
  border-radius: 2px;
  background: #409EFF;
}
.group-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.group-count {
  font-size: 12px;
  color: #909399;
}

/* 卡片网格 */
.process-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

/* 单个卡片 */
.process-card {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  cursor: pointer;
  transition: all 0.25s ease;
  border: 1px solid transparent;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
}
.process-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  border-color: #409EFF;
}
.process-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
}

/* 卡片图标 */
.card-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.card-icon i {
  font-size: 22px;
  color: #fff;
}

/* 卡片信息 */
.card-info {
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
  line-height: 1.4;
}
.card-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.card-footer {
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-version {
  font-size: 11px;
  color: #c0c4cc;
  background: #f5f7fa;
  padding: 1px 6px;
  border-radius: 4px;
}
.card-arrow {
  font-size: 14px;
  color: #409EFF;
  opacity: 0;
  transform: translateX(-6px);
  transition: all 0.25s ease;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 0;
  color: #c0c4cc;
}
.empty-state i {
  font-size: 48px;
  margin-bottom: 12px;
}
.empty-state p {
  font-size: 14px;
  color: #909399;
}

/* 填写表单阶段 */
.fill-header {
  padding: 5px 0;
}
.fill-footer {
  margin-top: 20px;
  text-align: center;
  padding-bottom: 20px;
}
</style>
