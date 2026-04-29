<template>
  <div class="app-container">
    <!-- 流程设计列表 -->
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
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="designList">
      <el-table-column label="流程编码" align="center" prop="code" />
      <el-table-column label="流程名称" align="center" prop="name" />
      <el-table-column label="版本" align="center" prop="version" width="80" />
      <el-table-column label="状态" align="center" prop="enable" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.enable === 1 ? 'success' : 'danger'">{{ scope.row.enable === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" />
      <el-table-column label="操作" align="center" width="260" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-s-promotion" @click="handleDeploy(scope.row)">部署</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 设计器全屏弹窗 -->
    <el-dialog :title="designerTitle" :visible.sync="designerVisible" fullscreen :close-on-click-modal="false" :destroy-on-close="true" @close="handleDesignerClose">
      <iframe
        ref="designerIframe"
        :src="designerSrc"
        frameborder="0"
        style="width: 100%; height: calc(100vh - 110px);"
        @load="onIframeLoad"
      ></iframe>
    </el-dialog>
  </div>
</template>

<script>
import { listDesign, getDesign, saveDesign, deployDesign, delDesign } from '@/api/activiti/flowDesign'

export default {
  name: 'FlowDesign',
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
        code: undefined
      },
      designerVisible: false,
      designerTitle: '',
      currentDesign: null,
      designerSrc: '/lowflow/index.html#/embed'
    }
  },
  created() {
    this.getList()
    window.addEventListener('message', this.handleMessage)
  },
  beforeDestroy() {
    window.removeEventListener('message', this.handleMessage)
  },
  methods: {
    getList() {
      this.loading = true
      listDesign(this.queryParams).then(response => {
        this.designList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleAdd() {
      this.currentDesign = null
      this.designerTitle = '新增流程设计'
      this.designerVisible = true
    },
    handleEdit(row) {
      this.currentDesign = row
      this.designerTitle = '编辑流程设计 - ' + row.name
      this.designerVisible = true
    },
    handleDeploy(row) {
      this.$confirm('确认部署流程"' + row.name + '"到Activiti引擎？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deployDesign(row.id).then(response => {
          if (response.code === 200) {
            this.$modal.msgSuccess('部署成功')
          } else {
            this.$modal.msgError(response.msg)
          }
        })
      }).catch(() => {})
    },
    handleDelete(row) {
      this.$modal.confirm('确认删除流程设计"' + row.name + '"？').then(() => {
        delDesign(row.id).then(() => {
          this.getList()
          this.$modal.msgSuccess('删除成功')
        })
      }).catch(() => {})
    },
    onIframeLoad() {
      if (this.currentDesign) {
        getDesign(this.currentDesign.id).then(response => {
          const data = response.data
          if (data.processJson) {
            const processModel = JSON.parse(data.processJson)
            this.$refs.designerIframe.contentWindow.postMessage({
              type: 'loadProcess',
              data: { process: processModel.process, fields: processModel.fields || [] }
            }, '*')
          }
        })
      }
    },
    handleMessage(event) {
      const { type, data } = event.data || {}
      if (type === 'save') {
        const saveData = {
          code: this.currentDesign ? this.currentDesign.code : 'flow_' + Date.now(),
          name: this.currentDesign ? this.currentDesign.name : '新流程',
          processJson: JSON.stringify({ process: data.process, fields: data.fields })
        }
        if (this.currentDesign) {
          saveData.id = this.currentDesign.id
        }
        saveDesign(saveData).then(response => {
          if (response.code === 200) {
            this.$modal.msgSuccess('保存成功')
            this.getList()
          }
        })
      } else if (type === 'deploy') {
        if (this.currentDesign) {
          deployDesign(this.currentDesign.id).then(response => {
            if (response.code === 200) {
              this.$modal.msgSuccess('部署成功')
            }
          })
        } else {
          this.$modal.msgWarning('请先保存流程后再部署')
        }
      }
    },
    handleDesignerClose() {
      this.currentDesign = null
    }
  }
}
</script>
