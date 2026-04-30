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

    <!-- 新建/编辑模型：全屏弹窗 -->
    <el-dialog :visible.sync="modelVisible" fullscreen :close-on-click-modal="false" :destroy-on-close="true" :show-close="false" append-to-body>
      <model-create
        v-if="modelVisible"
        :editId="editId"
        @back="handleModelBack"
      />
    </el-dialog>
  </div>
</template>

<script>
import { listDesign, deployDesign, delDesign } from '@/api/activiti/flowDesign'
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
        code: undefined
      },
      modelVisible: false,
      editId: null
    }
  },
  created() {
    this.getList()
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
      this.getList()
    }
  }
}
</script>
