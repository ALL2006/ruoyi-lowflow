<template>
  <div class="design-container">
    <!-- 左侧分组栏 -->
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
          <span class="menu-count">{{ total }}</span>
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

    <!-- 右侧主内容 -->
    <div class="design-main">
      <div class="app-container design-content">
        <!-- 搜索栏 -->
        <div class="search-section">
          <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
            <el-form-item label="流程名称" prop="name">
              <el-input v-model="queryParams.name" placeholder="请输入流程名称" clearable size="small" @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item label="流程编码" prop="code">
              <el-input v-model="queryParams.code" placeholder="请输入流程编码" clearable size="small" @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
              <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd">新增流程</el-button>
              <el-button type="success" plain icon="el-icon-document-copy" size="mini" @click="handleFromTemplate">从模板创建</el-button>
            </el-col>
            <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
          </el-row>
        </div>

        <!-- 当前分组标签 -->
        <div v-if="activeGroup" class="current-group-tag">
          <el-tag closable @close="handleGroupChange('')" type="info" effect="plain">
            {{ activeGroupLabel }}
          </el-tag>
        </div>

        <el-table v-loading="loading" :data="designList" stripe class="design-table">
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
          <el-table-column label="类型" align="center" width="80">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.isTemplate === 1" size="mini" type="warning">模板</el-tag>
              <span v-else class="text-muted">—</span>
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
              <el-button size="mini" type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="mini" type="text" icon="el-icon-s-promotion" @click="handleDeploy(scope.row)">部署</el-button>
              <el-button size="mini" type="text" icon="el-icon-delete" class="btn-danger" @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

        <!-- 新建/编辑模型：全屏弹窗 -->
        <el-dialog :visible.sync="modelVisible" fullscreen :close-on-click-modal="false" :destroy-on-close="true" :show-close="false" append-to-body>
          <model-create
            v-if="modelVisible"
            :editId="editId"
            @back="handleModelBack"
          />
        </el-dialog>

        <!-- 从模板创建对话框 -->
        <el-dialog title="从模板创建流程" :visible.sync="templateDialogVisible" width="650px" append-to-body>
          <el-table :data="templateList" v-loading="templateLoading" height="350" highlight-current-row
            @current-change="handleTemplateSelect" style="width: 100%">
            <el-table-column label="模板名称" align="center" min-width="140">
              <template slot-scope="scope">
                <div class="table-name-cell">
                  <div class="table-icon" :style="{ background: scope.row.iconColor || '#E6A23C' }">
                    <i :class="getIconClass(scope.row.icon)"></i>
                  </div>
                  <span>{{ scope.row.name }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="分组" align="center" prop="groupId" width="100">
              <template slot-scope="scope">
                <el-tag v-if="scope.row.groupId" size="mini" effect="plain" type="info">{{ scope.row.groupId }}</el-tag>
                <span v-else>—</span>
              </template>
            </el-table-column>
            <el-table-column label="版本" align="center" width="70">
              <template slot-scope="scope">
                <span class="version-tag">v{{ scope.row.version || 1 }}</span>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="selectedTemplate" style="margin-top: 16px;">
            <el-form :inline="true" size="small">
              <el-form-item label="新流程名称">
                <el-input v-model="newFlowName" placeholder="输入流程名称" style="width: 240px;" />
              </el-form-item>
            </el-form>
          </div>
          <div slot="footer">
            <el-button size="small" @click="templateDialogVisible = false">取消</el-button>
            <el-button type="primary" size="small" :disabled="!selectedTemplate" @click="handleCloneTemplate">确认创建</el-button>
          </div>
        </el-dialog>
      </div>
    </div>
  </div>
</template>

<script>
import { listDesign, deployDesign, delDesign, cloneFromTemplate } from '@/api/activiti/flowDesign'
import ModelCreate from './model-create.vue'

export default {
  name: 'FlowDesign',
  components: { ModelCreate },
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      designList: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: undefined,
        code: undefined,
        groupId: undefined
      },
      modelVisible: false,
      editId: null,
      activeGroup: '',
      groupList: [],
      allDesigns: [],
      // 模板相关
      templateDialogVisible: false,
      templateList: [],
      templateLoading: false,
      selectedTemplate: null,
      newFlowName: ''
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
    this.getList()
  },
  methods: {
    loadGroups() {
      this.getDicts('flow_group').then(res => {
        const seen = new Set()
        this.groupList = (res.data || []).filter(item => {
          if (seen.has(item.dictValue)) return false
          seen.add(item.dictValue)
          return true
        }).map(item => ({
          value: item.dictValue,
          label: item.dictLabel
        }))
      }).catch(() => {
        this.groupList = []
      })
    },
    getGroupCount(groupId) {
      if (!this.allDesigns.length) return 0
      return this.allDesigns.filter(d => d.groupId === groupId).length
    },
    getList() {
      this.loading = true
      listDesign(this.queryParams).then(response => {
        this.designList = response.rows
        this.total = response.total
        this.loading = false
      })
      if (this.allDesigns.length === 0) {
        listDesign({ pageNum: 1, pageSize: 9999 }).then(res => {
          this.allDesigns = res.rows || []
        })
      }
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.activeGroup = ''
      this.queryParams.groupId = undefined
      this.handleQuery()
    },
    handleGroupChange(key) {
      this.activeGroup = key
      this.queryParams.groupId = key || undefined
      this.queryParams.pageNum = 1
      this.getList()
    },
    handleAdd() {
      this.editId = null
      this.modelVisible = true
    },
    handleEdit(row) {
      this.editId = row.id
      this.modelVisible = true
    },
    handleDeploy(row) {
      this.$confirm('确认部署流程"' + row.name + '"到Activiti引擎？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deployDesign(row.id).then(response => {
          if (response.code === 200) {
            this.msgSuccess('部署成功')
          } else {
            this.msgError(response.msg)
          }
        })
      }).catch(() => {})
    },
    handleDelete(row) {
      this.$confirm('确认删除流程设计"' + row.name + '"？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        delDesign(row.id).then(() => {
          this.getList()
          this.msgSuccess('删除成功')
        })
      }).catch(() => {})
    },
    handleModelBack() {
      this.modelVisible = false
      this.editId = null
      this.allDesigns = []
      this.getList()
    },
    getIconClass(icon) {
      if (!icon) return 'el-icon-document'
      if (icon.startsWith('el-icon-')) return icon
      return 'el-icon-document'
    },
    handleFromTemplate() {
      this.selectedTemplate = null
      this.newFlowName = ''
      this.templateDialogVisible = true
      this.templateLoading = true
      listDesign({ isTemplate: 1, pageNum: 1, pageSize: 9999 }).then(res => {
        this.templateList = res.rows || []
        this.templateLoading = false
      }).catch(() => {
        this.templateLoading = false
      })
    },
    handleTemplateSelect(row) {
      this.selectedTemplate = row
      this.newFlowName = row ? row.name + ' (副本)' : ''
    },
    handleCloneTemplate() {
      if (!this.selectedTemplate) return
      cloneFromTemplate({
        templateId: this.selectedTemplate.id,
        newName: this.newFlowName || undefined
      }).then(res => {
        if (res.code === 200) {
          this.templateDialogVisible = false
          this.msgSuccess('创建成功')
          this.editId = res.data || res.msg
          this.modelVisible = true
        } else {
          this.msgError(res.msg || '创建失败')
        }
      })
    }
  }
}
</script>

<style scoped>
.design-container {
  display: flex;
  height: calc(100vh - 84px);
  background: #f0f2f5;
}

/* 左侧分组栏 */
.design-sidebar {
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
  font-size: 15px;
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
.sidebar-menu {
  padding: 8px 0;
  flex: 1;
  overflow-y: auto;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 13px 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #606266;
  font-size: 14px;
  position: relative;
  margin: 2px 8px;
  border-radius: 8px;
}
.menu-item i {
  font-size: 17px;
  margin-right: 10px;
  width: 17px;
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
.menu-count {
  font-size: 12px;
  color: #909399;
  background: #f0f2f5;
  padding: 1px 8px;
  border-radius: 10px;
  line-height: 1.4;
}
.menu-item--active .menu-count {
  background: #d9ecff;
  color: #409EFF;
}

/* 右侧内容 */
.design-main {
  flex: 1;
  overflow-y: auto;
}
.design-content {
  padding: 20px;
}
.search-section {
  margin-bottom: 16px;
}
.current-group-tag {
  margin-bottom: 12px;
}

/* 表格样式 */
.design-table {
  border-radius: 8px;
  overflow: hidden;
}
.table-name-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.table-icon {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.table-icon i {
  font-size: 14px;
  color: #fff;
}
.version-tag {
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 4px;
}
.status-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  margin-right: 4px;
  vertical-align: middle;
}
.status-dot--active {
  background: #67c23a;
  box-shadow: 0 0 4px rgba(103, 194, 58, 0.4);
}
.status-dot--inactive {
  background: #f56c6c;
  box-shadow: 0 0 4px rgba(245, 108, 108, 0.4);
}
.text-muted {
  color: #c0c4cc;
}
.btn-danger {
  color: #f56c6c !important;
}

/* 全屏弹窗：去掉 dialog 自带间距，让内容撑满 */
>>> .el-dialog.is-fullscreen {
  margin: 0 !important;
}
>>> .el-dialog.is-fullscreen .el-dialog__header {
  display: none;
}
>>> .el-dialog.is-fullscreen .el-dialog__body {
  padding: 0;
  height: 100vh;
  overflow: hidden;
}
</style>

<style>
/* 全屏弹窗：去掉 dialog 自带间距，让内容撑满 */
.el-dialog.is-fullscreen {
  margin: 0 !important;
}
.el-dialog.is-fullscreen .el-dialog__header {
  display: none;
}
.el-dialog.is-fullscreen .el-dialog__body {
  padding: 0 !important;
  height: 100vh;
  overflow: hidden;
}
</style>
