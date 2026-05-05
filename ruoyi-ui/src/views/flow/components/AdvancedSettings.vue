<template>
  <div class="advanced-settings">
    <div class="setting-card">
      <div class="setting-row">
        <div class="setting-label">
          <span>发起人撤销</span>
        </div>
        <div class="setting-content">
          <el-switch v-model="formData.withdrawEnabled" :active-value="1" :inactive-value="0" @change="onUpdate" />
          <template v-if="formData.withdrawEnabled === 1">
            <span class="setting-text">允许撤销</span>
            <el-input-number v-model="formData.withdrawDays" :min="1" :max="365" controls-position="right" size="small" style="width: 120px" @change="onUpdate" />
            <span class="setting-text">天内申请的流程</span>
          </template>
        </div>
      </div>
    </div>

    <div class="setting-card">
      <div class="setting-row">
        <div class="setting-label">
          <span>流程标题</span>
        </div>
        <div class="setting-content">
          <el-radio-group v-model="formData.titleType" @change="onUpdate">
            <el-radio :label="1">默认标题</el-radio>
            <el-radio :label="2">自定义标题</el-radio>
          </el-radio-group>
          <div v-if="formData.titleType === 2" style="margin-top: 10px;">
            <el-input v-model="formData.titleExpression" placeholder="请输入标题表达式，如：{发起人}-{部门}-{日期}" @input="onUpdate" />
          </div>
        </div>
      </div>
    </div>

    <div class="setting-card">
      <div class="setting-row">
        <div class="setting-label">
          <span>自定义打印模板</span>
        </div>
        <div class="setting-content">
          <el-switch v-model="formData.printEnabled" :active-value="1" :inactive-value="0" @change="onUpdate" />
        </div>
      </div>
    </div>

    <div class="setting-card">
      <div class="setting-row">
        <div class="setting-label">
          <span>审批人重复处理</span>
        </div>
        <div class="setting-content vertical-radios">
          <el-radio-group v-model="formData.duplicateHandler" @change="onUpdate">
            <el-radio :label="1">每次都要审批</el-radio>
            <el-radio :label="2">只审批一次，其余自动通过</el-radio>
            <el-radio :label="3">相邻审批节点自动通过</el-radio>
          </el-radio-group>
        </div>
      </div>
    </div>

    <div class="setting-card">
      <div class="setting-row">
        <div class="setting-label">
          <span>设为模板</span>
        </div>
        <div class="setting-content">
          <el-switch v-model="formData.isTemplate" :active-value="1" :inactive-value="0" @change="onUpdate" />
          <span class="setting-text">标记为模板后可在设计列表中作为模板使用</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AdvancedSettings',
  props: {
    modelData: { type: Object, required: true }
  },
  data() {
    return {
      formData: {
        withdrawEnabled: this.modelData.withdrawEnabled || 0,
        withdrawDays: this.modelData.withdrawDays || 31,
        titleType: this.modelData.titleType || 1,
        titleExpression: this.modelData.titleExpression || '',
        printEnabled: this.modelData.printEnabled || 0,
        duplicateHandler: this.modelData.duplicateHandler || 1,
        isTemplate: this.modelData.isTemplate || 0
      }
    }
  },
  watch: {
    modelData: {
      deep: true,
      handler(val) {
        this.formData = {
          withdrawEnabled: val.withdrawEnabled || 0,
          withdrawDays: val.withdrawDays || 31,
          titleType: val.titleType || 1,
          titleExpression: val.titleExpression || '',
          printEnabled: val.printEnabled || 0,
          duplicateHandler: val.duplicateHandler || 1,
          isTemplate: val.isTemplate || 0
        }
      }
    }
  },
  methods: {
    onUpdate() {
      this.$emit('update', { ...this.formData })
    }
  }
}
</script>

<style scoped>
.advanced-settings {
  padding: 20px;
}
.setting-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px 24px;
  margin-bottom: 16px;
}
.setting-row {
  display: flex;
  align-items: flex-start;
}
.setting-label {
  width: 140px;
  font-size: 14px;
  color: #333;
  font-weight: 500;
  padding-top: 6px;
  flex-shrink: 0;
}
.setting-content {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.setting-content.vertical-radios {
  flex-direction: column;
  align-items: flex-start;
}
.setting-text {
  font-size: 14px;
  color: #666;
}
</style>
