<template>
  <div class="model-create">
    <!-- 顶部导航栏 -->
    <div class="top-bar">
      <div class="top-left">
        <el-button type="text" icon="el-icon-arrow-left" @click="goBack">返回</el-button>
        <span class="model-title">{{ modelData.name || '新建模型' }}</span>
      </div>
      <div class="top-right">
        <el-button size="small" @click="handleSave">保存</el-button>
        <el-button size="small" type="primary" @click="handlePublish">发布</el-button>
      </div>
    </div>

    <!-- Tab导航 -->
    <div class="tab-nav">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ active: activeTab === tab.key }"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
        <span class="tab-arrow" v-if="activeTab === tab.key" />
      </div>
    </div>

    <!-- Tab内容区 -->
    <div class="tab-content">
      <div v-if="activeTab === 'basic'" class="tab-pane">
        <basic-settings
          :modelData="modelData"
          @update="onBasicUpdate"
          @save="handleSave"
          @next="goNext"
          @cancel="goBack"
        />
      </div>
      <div v-if="activeTab === 'form'" class="tab-pane full-height">
        <form-designer ref="formDesigner" :formJson="modelData.formJson" />
      </div>
      <div v-if="activeTab === 'flow'" class="tab-pane full-height">
        <flow-design-tab
          ref="flowDesignTab"
          :designId="modelData.id"
          @save="onFlowSave"
          @deploy="handlePublish"
        />
      </div>
      <div v-if="activeTab === 'advanced'" class="tab-pane">
        <advanced-settings
          :modelData="modelData"
          @update="onAdvancedUpdate"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { getDesign, saveDesign, deployDesign } from '@/api/activiti/flowDesign'
import BasicSettings from './components/BasicSettings.vue'
import FormDesigner from './components/FormDesigner.vue'
import FlowDesignTab from './components/FlowDesignTab.vue'
import AdvancedSettings from './components/AdvancedSettings.vue'

export default {
  name: 'ModelCreate',
  components: { BasicSettings, FormDesigner, FlowDesignTab, AdvancedSettings },
  props: {
    editId: { type: [Number, String], default: null }
  },
  data() {
    return {
      activeTab: 'basic',
      tabs: [
        { key: 'basic', label: '① 基础设置' },
        { key: 'form', label: '② 表单设计' },
        { key: 'flow', label: '③ 流程设计' },
        { key: 'advanced', label: '④ 高级设置' }
      ],
      modelData: {
        id: null,
        code: '',
        name: '新建模型',
        icon: 'user',
        iconColor: '#1890FF',
        groupId: '',
        admins: '',
        remark: '',
        processJson: '',
        formJson: '',
        withdrawEnabled: 0,
        withdrawDays: 31,
        titleType: 1,
        titleExpression: '',
        printEnabled: 0,
        duplicateHandler: 1,
        isTemplate: 0
      }
    }
  },
  created() {
    if (this.editId) {
      this.loadModel(this.editId)
    }
  },
  methods: {
    loadModel(id) {
      getDesign(id).then(res => {
        const data = res.data
        this.modelData = {
          id: data.id,
          code: data.code || '',
          name: data.name || '新建模型',
          icon: data.icon || 'user',
          iconColor: data.iconColor || '#1890FF',
          groupId: data.groupId || '',
          admins: data.admins || '',
          remark: data.remark || '',
          processJson: data.processJson || '',
          formJson: data.formJson || '',
          withdrawEnabled: data.withdrawEnabled || 0,
          withdrawDays: data.withdrawDays || 31,
          titleType: data.titleType || 1,
          titleExpression: data.titleExpression || '',
          printEnabled: data.printEnabled || 0,
          duplicateHandler: data.duplicateHandler || 1,
          isTemplate: data.isTemplate || 0
        }
      })
    },
    onBasicUpdate(data) {
      Object.assign(this.modelData, data)
    },
    onAdvancedUpdate(data) {
      Object.assign(this.modelData, data)
    },
    onFlowSave(processJson) {
      this.modelData.processJson = processJson
    },
    goNext() {
      const tabKeys = this.tabs.map(t => t.key)
      const idx = tabKeys.indexOf(this.activeTab)
      if (idx < tabKeys.length - 1) {
        this.activeTab = tabKeys[idx + 1]
      }
    },
    goBack() {
      this.$emit('back')
    },
    collectFormData() {
      if (this.$refs.formDesigner) {
        this.modelData.formJson = this.$refs.formDesigner.getFormData()
      }
    },
    collectProcessData() {
      const flowRef = this.$refs.flowDesignTab
      if (flowRef && flowRef.requestProcessData) {
        return flowRef.requestProcessData()
      }
      return Promise.resolve(null)
    },
    handleSave() {
      this.collectFormData()
      this.collectProcessData().then(processJson => {
        if (processJson) {
          this.modelData.processJson = processJson
        }
        if (!this.modelData.code) {
          this.modelData.code = 'flow_' + Date.now()
        }
        const data = { ...this.modelData }
        saveDesign(data).then(res => {
          if (res.code === 200) {
            this.$message.success('保存成功')
            if (!this.modelData.id && res.data) {
              this.modelData.id = res.data
            }
          } else if (res.msg && res.msg.includes('已被其他人修改')) {
            this.$confirm('数据已被其他人修改，是否刷新加载最新数据？', '保存冲突', {
              confirmButtonText: '刷新',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              if (this.modelData.id) this.loadModel(this.modelData.id)
            })
          } else {
            this.$message.error(res.msg || '保存失败')
          }
        })
      })
    },
    handlePublish(processJsonFromDeploy) {
      this.collectFormData()
      const doPublish = () => {
        if (typeof processJsonFromDeploy === 'string') {
          this.modelData.processJson = processJsonFromDeploy
        }
        if (!this.modelData.processJson) {
          this.$message.warning('请先在③流程设计中设计流程后再发布')
          return
        }
        if (!this.modelData.code) {
          this.modelData.code = 'flow_' + Date.now()
        }
        const data = { ...this.modelData }
        saveDesign(data).then(res => {
          if (res.code === 200) {
            if (!this.modelData.id && res.data) {
              this.modelData.id = res.data
            }
            deployDesign(this.modelData.id).then(res2 => {
              if (res2.code === 200) {
                this.$message.success('发布成功')
              } else {
                this.$message.error(res2.msg || '发布失败')
              }
            })
          } else {
            this.$message.error(res.msg || '保存失败，无法发布')
          }
        })
      }
      this.collectProcessData().then(processJson => {
        if (processJson) {
          this.modelData.processJson = processJson
        }
        doPublish()
      })
    }
  }
}
</script>

<style scoped>
.model-create {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}
.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 50px;
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  flex-shrink: 0;
}
.top-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.model-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}
.top-right {
  display: flex;
  gap: 8px;
}
.tab-nav {
  display: flex;
  background: #fff;
  border-bottom: 2px solid #e8e8e8;
  padding: 0 20px;
  flex-shrink: 0;
  position: relative;
  z-index: 10;
}
.tab-item {
  position: relative;
  padding: 12px 24px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: color 0.2s;
  user-select: none;
}
.tab-item:hover {
  color: #1890FF;
}
.tab-item.active {
  color: #1890FF;
  font-weight: 500;
}
.tab-arrow {
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 0;
  border-left: 6px solid transparent;
  border-right: 6px solid transparent;
  border-bottom: 6px solid #1890FF;
}
.tab-content {
  flex: 1;
  overflow: hidden;
  min-height: 0;
  margin-top: 8px;
}
.tab-pane {
  padding: 16px;
}
.tab-pane.full-height {
  height: 100%;
  padding: 0;
  overflow: hidden;
}
</style>
