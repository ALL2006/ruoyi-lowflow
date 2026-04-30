<template>
  <div class="basic-settings">
    <el-form ref="form" :model="formData" :rules="rules" label-width="100px" size="small">
      <el-form-item label="图标" prop="icon">
        <icon-color-picker
          :icon.sync="formData.icon"
          :iconColor.sync="formData.iconColor"
          @change="onUpdate"
        />
      </el-form-item>

      <el-form-item label="标识" prop="code">
        <el-input v-model="formData.code" placeholder="请输入标识（如果为空则由系统自动生成）" @input="onUpdate" />
      </el-form-item>

      <el-form-item label="名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入名称" @input="onUpdate" />
      </el-form-item>

      <el-form-item label="分组" prop="groupId">
        <el-select v-model="formData.groupId" placeholder="请选择分组" clearable @change="onUpdate">
          <el-option
            v-for="dict in groupOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="描述" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="4" placeholder="请输入描述" resize="vertical" @input="onUpdate" />
      </el-form-item>

      <el-form-item label="流程管理员" prop="admins">
        <user-selector v-model="formData.admins" @change="onUpdate" />
      </el-form-item>
    </el-form>

    <div class="form-actions">
      <el-button @click="$emit('cancel')">取消</el-button>
      <el-button type="primary" @click="handleSave">保存</el-button>
      <el-button type="primary" @click="handleNext">下一步</el-button>
    </div>
  </div>
</template>

<script>
import IconColorPicker from './IconColorPicker.vue'
import UserSelector from './UserSelector.vue'

export default {
  name: 'BasicSettings',
  components: { IconColorPicker, UserSelector },
  props: {
    modelData: { type: Object, required: true }
  },
  data() {
    return {
      formData: {
        icon: this.modelData.icon || 'user',
        iconColor: this.modelData.iconColor || '#1890FF',
        code: this.modelData.code || '',
        name: this.modelData.name || '新建模型',
        groupId: this.modelData.groupId || '',
        remark: this.modelData.remark || '',
        admins: this.modelData.admins || ''
      },
      groupOptions: [],
      rules: {
        name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        groupId: [{ required: true, message: '请选择分组', trigger: 'change' }],
        admins: [{ required: true, message: '请选择流程管理员', trigger: 'change' }]
      }
    }
  },
  watch: {
    modelData: {
      deep: true,
      handler(val) {
        this.formData = {
          icon: val.icon || 'user',
          iconColor: val.iconColor || '#1890FF',
          code: val.code || '',
          name: val.name || '新建模型',
          groupId: val.groupId || '',
          remark: val.remark || '',
          admins: val.admins || ''
        }
      }
    }
  },
  created() {
    this.loadGroups()
  },
  methods: {
    loadGroups() {
      this.getDicts('flow_group').then(res => {
        const seen = new Set()
        this.groupOptions = (res.data || []).filter(item => {
          if (seen.has(item.dictValue)) return false
          seen.add(item.dictValue)
          return true
        })
      }).catch(() => {
        this.groupOptions = []
      })
    },
    onUpdate() {
      this.$emit('update', { ...this.formData })
    },
    handleSave() {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.$emit('update', { ...this.formData })
          this.$emit('save')
        }
      })
    },
    handleNext() {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.$emit('update', { ...this.formData })
          this.$emit('next')
        }
      })
    }
  }
}
</script>

<style scoped>
.basic-settings {
  padding: 20px;
  max-width: 700px;
}
.form-actions {
  padding-top: 20px;
  border-top: 1px solid #eee;
  margin-top: 20px;
}
</style>
