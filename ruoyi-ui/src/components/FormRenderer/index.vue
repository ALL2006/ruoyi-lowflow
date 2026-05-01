<template>
  <div class="form-renderer">
    <el-form
      ref="innerForm"
      :model="formValues"
      :rules="formRules"
      :size="formConf.size"
      :label-position="formConf.labelPosition"
      :label-width="(formConf.labelWidth || 100) + 'px'"
      :disabled="isReadonly"
    >
      <el-row :gutter="formConf.gutter || 15">
        <template v-for="item in parsedDrawingList">
          <template v-for="(_, onlyKey) in [null]">
            <!-- 分割线 -->
            <el-col v-if="item.tag === 'el-divider'" :span="item.span || 24" :key="item.renderKey || item.formId || onlyKey">
              <el-divider>{{ item.label }}</el-divider>
            </el-col>
            <!-- 容器类型：分栏(el-row)/明细表(flow-detail-table)/折叠面板(el-collapse)/卡片(el-card) -->
            <el-col v-else-if="item.layout === 'rowFormItem' && item.children && item.children.length" :span="item.span || 24" :key="item.renderKey || item.formId || onlyKey">
              <fieldset v-if="item.tag === 'flow-detail-table'" class="advanced-placeholder">
                <legend>{{ item.label || '明细表' }}（待实现）</legend>
                <p class="placeholder-text">明细表功能将在后续版本支持</p>
              </fieldset>
              <el-collapse v-else-if="item.tag === 'el-collapse'" v-model="collapseActive">
                <el-collapse-item :title="item.label || '折叠面板'" :name="item.formId || 'default'">
                  <el-row :gutter="item.gutter || 15">
                    <template v-for="child in item.children">
                      <el-col v-if="child.vModel && (isFieldHidden(child.vModel) || !isFieldVisible(child))" v-show="false" :span="0" :key="child.renderKey || child.formId" />
                      <el-col v-else :span="child.span || 24" :key="child.renderKey || child.formId">
                        <template v-if="child.tag === 'el-divider'">
                          <el-divider>{{ child.label }}</el-divider>
                        </template>
                        <template v-else-if="child.vModel">
                          <el-form-item :label="child.label" :prop="child.vModel" :required="child.required">
                            <field-renderer :conf="child" :value="formValues[child.vModel]" :readonly="isFieldReadonly(child.vModel)" @input="val => setFieldValue(child.vModel, val)" />
                          </el-form-item>
                        </template>
                        <template v-else>
                          <field-renderer :conf="child" :value="undefined" :readonly="isReadonly" @input="() => {}" />
                        </template>
                      </el-col>
                    </template>
                  </el-row>
                </el-collapse-item>
              </el-collapse>
              <el-card v-else-if="item.tag === 'el-card'" shadow="never" class="container-card">
                <div slot="header">{{ item.label || '卡片' }}</div>
                <el-row :gutter="item.gutter || 15">
                  <template v-for="child in item.children">
                    <el-col v-if="child.vModel && (isFieldHidden(child.vModel) || !isFieldVisible(child))" v-show="false" :span="0" :key="child.renderKey || child.formId" />
                    <el-col v-else :span="child.span || 24" :key="child.renderKey || child.formId">
                      <template v-if="child.tag === 'el-divider'">
                        <el-divider>{{ child.label }}</el-divider>
                      </template>
                      <template v-else-if="child.vModel">
                        <el-form-item :label="child.label" :prop="child.vModel" :required="child.required">
                          <field-renderer :conf="child" :value="formValues[child.vModel]" :readonly="isFieldReadonly(child.vModel)" @input="val => setFieldValue(child.vModel, val)" />
                        </el-form-item>
                      </template>
                      <template v-else>
                        <field-renderer :conf="child" :value="undefined" :readonly="isReadonly" @input="() => {}" />
                      </template>
                    </el-col>
                  </template>
                </el-row>
              </el-card>
              <!-- el-row 分栏布局 -->
              <el-row v-else :gutter="item.gutter || 15">
                <template v-for="child in item.children">
                  <el-col v-if="child.vModel && (isFieldHidden(child.vModel) || !isFieldVisible(child))" v-show="false" :span="0" :key="child.renderKey || child.formId" />
                  <el-col v-else :span="child.span || 24" :key="child.renderKey || child.formId">
                    <template v-if="child.tag === 'el-divider'">
                      <el-divider>{{ child.label }}</el-divider>
                    </template>
                    <template v-else-if="child.vModel">
                      <el-form-item :label="child.label" :prop="child.vModel" :required="child.required">
                        <field-renderer :conf="child" :value="formValues[child.vModel]" :readonly="isFieldReadonly(child.vModel)" @input="val => setFieldValue(child.vModel, val)" />
                      </el-form-item>
                    </template>
                    <template v-else>
                      <field-renderer :conf="child" :value="undefined" :readonly="isReadonly" @input="() => {}" />
                    </template>
                  </el-col>
                </template>
              </el-row>
            </el-col>
            <!-- 普通字段（有 vModel）— hidden/visibleOn不满足时不渲染 -->
            <el-col v-else-if="item.vModel && !isFieldHidden(item.vModel) && isFieldVisible(item)" :span="item.span || 24" :key="item.renderKey || item.formId || onlyKey">
              <el-form-item :label="item.label" :prop="item.vModel" :required="item.required">
                <field-renderer :conf="item" :value="formValues[item.vModel]" :readonly="isFieldReadonly(item.vModel)" @input="val => setFieldValue(item.vModel, val)" />
              </el-form-item>
            </el-col>
            <!-- hidden 或 visibleOn 不满足的字段占位 -->
            <el-col v-else-if="item.vModel" v-show="false" :span="0" :key="item.renderKey || item.formId || onlyKey" />
            <!-- 无 vModel 的独立高级字段 -->
            <el-col v-else :span="item.span || 24" :key="item.renderKey || item.formId || onlyKey">
              <field-renderer :conf="item" :value="undefined" :readonly="isReadonly" @input="() => {}" />
            </el-col>
          </template>
        </template>
      </el-row>
    </el-form>
  </div>
</template>

<script>
const FieldRenderer = {
  name: 'FieldRenderer',
  props: {
    conf: { type: Object, required: true },
    value: { default: undefined },
    readonly: { type: Boolean, default: false }
  },
  computed: {
    modelVal: {
      get() { return this.value },
      set(val) { this.$emit('input', val) }
    }
  },
  render(h) {
    const c = this.conf
    if (!c || !c.tag) return h('span', '')

    const disabled = this.readonly || c.disabled

    // 只读模式下显示文本（switch/rate/slider 保持组件形式但disabled）
    if (this.readonly && !['el-switch', 'el-rate', 'el-slider'].includes(c.tag)) {
      if (c.tag === 'el-select') {
        const opt = (c.options || []).find(o => o.value === this.value)
        return h('span', opt ? opt.label : (this.value != null ? String(this.value) : ''))
      }
      if (c.tag === 'el-radio-group') {
        const opt = (c.options || []).find(o => o.value === this.value)
        return h('span', opt ? opt.label : (this.value != null ? String(this.value) : ''))
      }
      if (c.tag === 'el-checkbox-group') {
        const vals = Array.isArray(this.value) ? this.value : []
        const labels = (c.options || []).filter(o => vals.includes(o.value)).map(o => o.label)
        return h('span', labels.join('、') || '无')
      }
      if (c.tag === 'el-upload') {
        const files = Array.isArray(this.value) ? this.value : (this.value ? String(this.value).split(',') : [])
        return h('div', files.length > 0 ? files.map(f => h('a', {
          style: { display: 'block', color: '#1890ff', fontSize: '13px', marginBottom: '4px' },
          attrs: { href: f, target: '_blank' }
        }, f.split('/').pop() || f)) : [h('span', '无附件')])
      }
      if (c.tag === 'el-divider') {
        return h('el-divider', c.label || '')
      }
      // 所有 flow-* 高级组件：只读模式
      if (c.tag.startsWith('flow-')) {
        return h('div', {
          style: { background: '#f5f7fa', border: '1px dashed #dcdfe6', borderRadius: '4px', padding: '10px', color: '#909399', textAlign: 'center', fontSize: '13px' }
        }, [
          h('span', (c.label || c.tag) + '（待实现）'),
          this.value != null ? h('span', { style: { marginLeft: '8px', color: '#606266' } }, String(this.value)) : null
        ])
      }
      return h('span', this.value != null && this.value !== '' ? String(this.value) : '—')
    }

    // ========== 编辑模式 ==========

    // 基础字段
    if (c.tag === 'el-input') {
      return h('el-input', {
        props: { value: this.modelVal, type: c.type || 'text', placeholder: c.placeholder || '请输入', disabled, rows: c.type === 'textarea' ? 3 : undefined },
        on: { input: v => { this.modelVal = v } }
      })
    }
    if (c.tag === 'el-input-number') {
      return h('el-input-number', {
        props: { value: this.modelVal, min: c.min, max: c.max, step: c.step || 1, disabled, controlsPosition: 'right', placeholder: c.placeholder || '请输入' },
        on: { input: v => { this.modelVal = v } },
        style: { width: '100%' }
      })
    }
    if (c.tag === 'el-select') {
      return h('el-select', {
        props: { value: this.modelVal, placeholder: c.placeholder || '请选择', disabled, clearable: true },
        on: { input: v => { this.modelVal = v } },
        style: { width: '100%' }
      }, (c.options || []).map(o => h('el-option', { props: { label: o.label, value: o.value, key: o.value } })))
    }
    if (c.tag === 'el-radio-group') {
      return h('el-radio-group', {
        props: { value: this.modelVal, disabled },
        on: { input: v => { this.modelVal = v } }
      }, (c.options || []).map(o => h('el-radio', { props: { label: o.value, key: o.value } }, o.label)))
    }
    if (c.tag === 'el-checkbox-group') {
      return h('el-checkbox-group', {
        props: { value: this.modelVal || [], disabled },
        on: { input: v => { this.modelVal = v } }
      }, (c.options || []).map(o => h('el-checkbox', { props: { label: o.value, key: o.value } }, o.label)))
    }
    if (c.tag === 'el-switch') {
      return h('el-switch', {
        props: { value: this.modelVal, disabled, activeValue: c['active-value'] !== undefined ? c['active-value'] : true, inactiveValue: c['inactive-value'] !== undefined ? c['inactive-value'] : false },
        on: { input: v => { this.modelVal = v } }
      })
    }
    if (c.tag === 'el-date-picker') {
      const isRange = c.type === 'daterange'
      return h('el-date-picker', {
        props: {
          value: this.modelVal, type: c.type || 'date', format: c.format || 'yyyy-MM-dd',
          valueFormat: c['value-format'] || 'yyyy-MM-dd', placeholder: c.placeholder || '请选择',
          disabled, 'range-separator': isRange ? '至' : undefined,
          'start-placeholder': isRange ? '开始日期' : undefined,
          'end-placeholder': isRange ? '结束日期' : undefined
        },
        on: { input: v => { this.modelVal = v } },
        style: { width: '100%' }
      })
    }
    if (c.tag === 'el-time-picker') {
      const isRange = c.isRange || c['is-range']
      return h('el-time-picker', {
        props: {
          value: this.modelVal, format: c.format || 'HH:mm:ss',
          valueFormat: c['value-format'] || 'HH:mm:ss', placeholder: c.placeholder || '请选择',
          disabled, isRange: !!isRange, 'range-separator': isRange ? '至' : undefined,
          'start-placeholder': isRange ? '开始时间' : undefined,
          'end-placeholder': isRange ? '结束时间' : undefined
        },
        on: { input: v => { this.modelVal = v } },
        style: { width: '100%' }
      })
    }
    if (c.tag === 'el-rate') {
      return h('el-rate', {
        props: { value: this.modelVal || 0, max: c.max || 5, disabled },
        on: { input: v => { this.modelVal = v } }
      })
    }
    if (c.tag === 'el-slider') {
      return h('el-slider', {
        props: { value: this.modelVal || 0, min: c.min || 0, max: c.max || 100, step: c.step || 1, disabled },
        on: { input: v => { this.modelVal = v } }
      })
    }
    if (c.tag === 'el-upload') {
      if (this.readonly) {
        const files = Array.isArray(this.value) ? this.value : (this.value ? String(this.value).split(',') : [])
        return h('div', files.length > 0 ? files.map(f => h('a', {
          style: { display: 'block', color: '#1890ff', fontSize: '13px', marginBottom: '4px' },
          attrs: { href: f, target: '_blank' }
        }, f.split('/').pop() || f)) : [h('span', '无附件')])
      }
      const self = this
      return h('el-upload', {
        props: {
          action: process.env.VUE_APP_BASE_API + '/common/upload',
          headers: { Authorization: 'Bearer ' + (localStorage.getItem('token') || '') },
          'list-type': c['list-type'] || 'text',
          'auto-upload': true,
          disabled,
          multiple: c.multiple || false,
          'file-list': []
        },
        on: {
          'on-success': (response, file, fileList) => {
            if (response.code === 200) {
              const current = Array.isArray(self.modelVal) ? [...self.modelVal] : (self.modelVal ? String(self.modelVal).split(',') : [])
              current.push(response.fileName)
              self.modelVal = current.join(',')
            } else {
              self.$message && self.$message.error(response.msg || '上传失败')
            }
          },
          'on-remove': (file, fileList) => {
            const current = Array.isArray(self.modelVal) ? [...self.modelVal] : (self.modelVal ? String(self.modelVal).split(',') : [])
            const name = file.response && file.response.fileName ? file.response.fileName : file.name
            const idx = current.indexOf(name)
            if (idx > -1) current.splice(idx, 1)
            self.modelVal = current.join(',')
          },
          'on-error': () => {
            self.$message && self.$message.error('上传失败')
          }
        }
      }, [h('el-button', { props: { size: 'small', type: 'primary' } }, c.buttonText || '点击上传')])
    }
    if (c.tag === 'el-divider') {
      return h('el-divider', c.label || '')
    }

    // flow-user-select / flow-org-select / flow-role-select：基础实现（禁用输入框）
    if (c.tag === 'flow-user-select' || c.tag === 'flow-org-select' || c.tag === 'flow-role-select') {
      return h('el-input', {
        props: { value: this.modelVal, placeholder: c.placeholder || '请选择', disabled: true },
        on: { input: v => { this.modelVal = v } }
      })
    }

    // 所有其他 flow-* 高级组件：灰色占位框
    if (c.tag.startsWith('flow-')) {
      return h('div', {
        style: { background: '#f5f7fa', border: '1px dashed #dcdfe6', borderRadius: '4px', padding: '10px', color: '#909399', textAlign: 'center', fontSize: '13px' }
      }, (c.label || c.tag) + '（待实现）')
    }

    // el-collapse / el-card / el-row 等容器不应出现在 FieldRenderer 里，但兜底
    if (['el-collapse', 'el-card', 'el-row'].includes(c.tag)) {
      return h('div', {
        style: { background: '#f5f7fa', border: '1px dashed #dcdfe6', borderRadius: '4px', padding: '10px', color: '#909399', textAlign: 'center', fontSize: '13px' }
      }, (c.label || c.tag) + '（容器组件）')
    }

    // 兜底：文本输入
    return h('el-input', {
      props: { value: this.modelVal, placeholder: c.placeholder || '请输入', disabled },
      on: { input: v => { this.modelVal = v } }
    })
  }
}

export default {
  name: 'FormRenderer',
  components: { FieldRenderer },
  props: {
    formJson: { type: [String, Object], required: true },
    formData: { type: Object, default: () => ({}) },
    mode: { type: String, default: 'fill', validator: v => ['fill', 'readonly'].includes(v) },
    fieldPermissions: { type: Object, default: () => ({}) }
  },
  data() {
    return {
      formValues: {},
      formRules: {},
      formConf: { formRef: 'elForm', labelWidth: 100, size: 'small', labelPosition: 'right', gutter: 15, disabled: false, span: 24 },
      parsedDrawingList: [],
      collapseActive: ['default']
    }
  },
  computed: {
    isReadonly() {
      return this.mode === 'readonly'
    }
  },
  watch: {
    formJson: {
      immediate: true,
      handler() { this.initForm() }
    }
  },
  methods: {
    getFieldPermission(vModel) {
      if (!vModel || !this.fieldPermissions) return null
      return this.fieldPermissions[vModel] || null
    },
    isFieldHidden(vModel) {
      return this.getFieldPermission(vModel) === 'hidden'
    },
    isFieldReadonly(vModel) {
      return this.isReadonly || this.getFieldPermission(vModel) === 'readonly'
    },
    isFieldVisible(item) {
      if (!item.visibleOn) return true
      const rule = item.visibleOn
      const currentVal = this.formValues[rule.field]
      switch (rule.op) {
        case 'eq': return currentVal === rule.value
        case 'neq': return currentVal !== rule.value
        case 'contains': return String(currentVal || '').indexOf(rule.value) !== -1
        case 'empty': return !currentVal
        case 'notEmpty': return !!currentVal
        default: return true
      }
    },
    initForm() {
      let parsed = {}
      if (typeof this.formJson === 'string') {
        try { parsed = JSON.parse(this.formJson) } catch { return }
      } else if (typeof this.formJson === 'object') {
        parsed = this.formJson
      }
      if (!parsed || !parsed.drawingList) return

      const drawingList = parsed.drawingList || []
      const formConf = parsed.formConf || {}

      this.formConf = { ...this.formConf, ...formConf }
      this.parsedDrawingList = this.processDrawingList(drawingList)

      const values = {}
      const rules = {}
      this.collectFields(this.parsedDrawingList).forEach(item => {
        if (!item.vModel) return
        if (this.formData && this.formData[item.vModel] !== undefined) {
          values[item.vModel] = this.formData[item.vModel]
        } else if (item.defaultValue !== undefined && item.defaultValue !== null) {
          values[item.vModel] = item.defaultValue
        } else {
          if (item.tag === 'el-switch') values[item.vModel] = false
          else if (item.tag === 'el-rate') values[item.vModel] = 0
          else if (item.tag === 'el-slider') values[item.vModel] = 0
          else if (item.tag === 'el-input-number') values[item.vModel] = undefined
          else if (item.tag === 'el-checkbox-group') values[item.vModel] = []
          else values[item.vModel] = ''
        }
        if (item.required) {
          rules[item.vModel] = [{ required: true, message: (item.label || '') + '不能为空', trigger: ['blur', 'change'] }]
        }
      })
      this.formValues = values
      this.formRules = rules
    },
    processDrawingList(list) {
      if (!Array.isArray(list)) return []
      return list.map(item => {
        const processed = { ...item, renderKey: (item.formId || '') + '_' + Math.random().toString(36).substr(2, 6) }
        // 兼容type字段：formJson设计器用type，渲染器用tag，自动映射
        if (!processed.tag && processed.type) {
          const typeTagMap = {
            'input': 'el-input', 'textarea': 'el-input', 'input-number': 'el-input-number',
            'select': 'el-select', 'radio': 'el-radio-group', 'checkbox': 'el-checkbox-group',
            'date': 'el-date-picker', 'time': 'el-time-picker', 'rate': 'el-rate',
            'switch': 'el-switch', 'slider': 'el-slider', 'upload': 'el-upload',
            'color-picker': 'el-color-picker'
          }
          processed.tag = typeTagMap[processed.type]
          // textarea需要设置el-input的type属性
          if (processed.type === 'textarea') {
            processed.type = 'textarea'
          }
        }
        if (item.children && Array.isArray(item.children)) {
          processed.children = this.processDrawingList(item.children)
        }
        return processed
      })
    },
    collectFields(list) {
      const fields = []
      if (!Array.isArray(list)) return fields
      list.forEach(item => {
        if (item.vModel) {
          fields.push(item)
        }
        if (item.children && Array.isArray(item.children)) {
          fields.push(...this.collectFields(item.children))
        }
      })
      return fields
    },
    setFieldValue(vModel, val) {
      this.$set(this.formValues, vModel, val)
    },
    validate() {
      return new Promise((resolve, reject) => {
        if (this.isReadonly) { resolve(); return }
        this.$refs.innerForm.validate(valid => {
          if (valid) resolve()
          else reject(new Error('表单校验未通过'))
        })
      })
    },
    getFormData() {
      return { ...this.formValues }
    },
    resetForm() {
      this.$refs.innerForm && this.$refs.innerForm.resetFields()
    }
  }
}
</script>

<style scoped>
.form-renderer {
  padding: 10px 0;
}
.advanced-placeholder {
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  padding: 12px;
  margin: 0;
  background: #f5f7fa;
}
.advanced-placeholder legend {
  color: #909399;
  font-size: 13px;
  padding: 0 8px;
}
.placeholder-text {
  color: #c0c4cc;
  text-align: center;
  margin: 8px 0 0 0;
  font-size: 13px;
}
.container-card {
  margin-bottom: 12px;
}
.container-card >>> .el-card__header {
  padding: 10px 15px;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}
</style>
