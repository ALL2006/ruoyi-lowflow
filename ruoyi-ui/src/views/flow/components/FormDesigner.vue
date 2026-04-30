<template>
  <div class="form-designer">
    <!-- 左侧组件库 -->
    <div class="left-board">
      <el-scrollbar class="left-scrollbar">
        <div class="components-list">
          <el-tabs v-model="leftTab">
            <el-tab-pane label="组件库" name="components">
              <div class="components-title">基础字段</div>
              <draggable
                class="components-draggable"
                :list="basicFields"
                :group="{ name: 'formGroup', pull: 'clone', put: false }"
                :clone="cloneItem"
                draggable=".components-item"
                :sort="false"
              >
                <div
                  v-for="(item, index) in basicFields"
                  :key="index"
                  class="components-item"
                  @click="addItem(item)"
                >
                  <div class="components-body">
                    <i :class="item.icon" />
                    {{ item.label }}
                  </div>
                </div>
              </draggable>

              <div class="components-title">高级字段</div>
              <draggable
                class="components-draggable"
                :list="advancedFields"
                :group="{ name: 'formGroup', pull: 'clone', put: false }"
                :clone="cloneItem"
                draggable=".components-item"
                :sort="false"
              >
                <div
                  v-for="(item, index) in advancedFields"
                  :key="index"
                  class="components-item"
                  @click="addItem(item)"
                >
                  <div class="components-body">
                    <i :class="item.icon" />
                    {{ item.label }}
                  </div>
                </div>
              </draggable>
            </el-tab-pane>
            <el-tab-pane label="模板" name="templates">
              <div class="template-tip">暂无模板</div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-scrollbar>
    </div>

    <!-- 中间画布区 -->
    <div class="center-board">
      <el-scrollbar class="center-scrollbar">
        <div class="canvas-area" @click="clearActive">
          <el-form
            :size="formConf.size"
            :label-position="formConf.labelPosition"
            :label-width="formConf.labelWidth + 'px'"
            :disabled="formConf.disabled"
          >
            <draggable
              class="drawing-board"
              :list="drawingList"
              :group="{ name: 'formGroup' }"
              animation="340"
              draggable=".drawing-item"
            >
              <draggable-item
                v-for="(item, index) in drawingList"
                :key="item.renderKey"
                :element="item"
                :index="index"
                :drawing-list="drawingList"
                :active-id="activeId"
                :form-conf="formConf"
                @activeItem="activeItem"
                @copyItem="copyItem"
                @deleteItem="deleteItem"
              />
            </draggable>
            <div v-if="!drawingList.length" class="empty-tip">
              从左侧拖入或点选组件进行表单设计
            </div>
          </el-form>
        </div>
      </el-scrollbar>
    </div>

    <!-- 右侧属性区 -->
    <div class="right-board">
      <el-tabs v-model="rightTab" class="right-tabs">
        <el-tab-pane label="组件属性" name="component">
          <div v-if="!activeData" class="empty-tip">请选择组件</div>
          <el-scrollbar v-else class="right-scrollbar">
            <el-form size="small" label-width="80px">
              <el-form-item label="标签">
                <el-input v-model="activeData.label" placeholder="标签" @input="onPropChange" />
              </el-form-item>
              <el-form-item label="占位提示">
                <el-input v-model="activeData.placeholder" placeholder="占位提示" @input="onPropChange" />
              </el-form-item>
              <template v-if="activeData.tag === 'el-switch'">
                <el-form-item label="默认值">
                  <el-switch v-model="activeData.defaultValue" @change="onPropChange" />
                </el-form-item>
              </template>
              <template v-else-if="activeData.tag === 'el-input-number' || activeData.tag === 'el-rate' || activeData.tag === 'el-slider'">
                <el-form-item label="默认值">
                  <el-input-number v-model="activeData.defaultValue" @change="onPropChange" />
                </el-form-item>
              </template>
              <template v-else-if="!isNoDefaultValue(activeData.tag)">
                <el-form-item label="默认值">
                  <el-input v-model="activeData.defaultValue" placeholder="默认值" @input="onPropChange" />
                </el-form-item>
              </template>
              <el-form-item label="必填">
                <el-switch v-model="activeData.required" @change="onPropChange" />
              </el-form-item>
              <el-form-item label="禁用">
                <el-switch v-model="activeData.disabled" @change="onPropChange" />
              </el-form-item>
              <el-form-item label="宽度(列)">
                <el-slider v-model="activeData.span" :min="6" :max="24" :step="6" show-stops @change="onPropChange" />
              </el-form-item>
              <template v-if="activeData.options">
                <el-form-item label="选项">
                  <div class="option-list">
                    <div v-for="(opt, i) in activeData.options" :key="i" class="option-row">
                      <el-input v-model="opt.label" placeholder="标签" size="mini" style="width: 100px" @input="onPropChange" />
                      <el-input v-model="opt.value" placeholder="值" size="mini" style="width: 80px" @input="onPropChange" />
                      <i class="el-icon-delete option-del" @click="removeOption(i)" />
                    </div>
                    <el-button type="text" icon="el-icon-plus" @click="addOption">添加选项</el-button>
                  </div>
                </el-form-item>
              </template>
            </el-form>
          </el-scrollbar>
        </el-tab-pane>
        <el-tab-pane label="表单属性" name="form">
          <el-scrollbar class="right-scrollbar">
            <el-form size="small" label-width="80px">
              <el-form-item label="标签位置">
                <el-radio-group v-model="formConf.labelPosition">
                  <el-radio-button label="left">左</el-radio-button>
                  <el-radio-button label="right">右</el-radio-button>
                  <el-radio-button label="top">上</el-radio-button>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="标签宽度">
                <el-input-number v-model="formConf.labelWidth" :min="60" :max="200" />
              </el-form-item>
              <el-form-item label="组件尺寸">
                <el-radio-group v-model="formConf.size">
                  <el-radio-button label="medium">中</el-radio-button>
                  <el-radio-button label="small">小</el-radio-button>
                  <el-radio-button label="mini">极小</el-radio-button>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="栅格间隔">
                <el-input-number v-model="formConf.gutter" :min="0" :max="30" />
              </el-form-item>
            </el-form>
          </el-scrollbar>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import draggable from 'vuedraggable'
import DraggableItem from './DraggableItem.vue'

let idGlobal = 100

const basicFieldTemplates = [
  { label: '单行文本', tag: 'el-input', icon: 'el-icon-edit-outline', layout: 'colFormItem', tagIcon: 'input' },
  { label: '计算器', tag: 'el-input-number', icon: 'el-icon-s-grid', layout: 'colFormItem', tagIcon: 'number' },
  { label: '多行文本', tag: 'el-input', icon: 'el-icon-document', layout: 'colFormItem', tagIcon: 'textarea', type: 'textarea' },
  { label: '下拉选择', tag: 'el-select', icon: 'el-icon-arrow-down', layout: 'colFormItem', tagIcon: 'select' },
  { label: '单选框组', tag: 'el-radio-group', icon: 'el-icon-circle-check', layout: 'colFormItem', tagIcon: 'radio' },
  { label: '多选框组', tag: 'el-checkbox-group', icon: 'el-icon-finished', layout: 'colFormItem', tagIcon: 'checkbox' },
  { label: '开关', tag: 'el-switch', icon: 'el-icon-open', layout: 'colFormItem', tagIcon: 'switch' },
  { label: '日期选择', tag: 'el-date-picker', icon: 'el-icon-date', layout: 'colFormItem', tagIcon: 'date', type: 'date' },
  { label: '日期范围', tag: 'el-date-picker', icon: 'el-icon-date', layout: 'colFormItem', tagIcon: 'date-range', type: 'daterange' },
  { label: '时间选择', tag: 'el-time-picker', icon: 'el-icon-time', layout: 'colFormItem', tagIcon: 'time' },
  { label: '时间范围', tag: 'el-time-picker', icon: 'el-icon-time', layout: 'colFormItem', tagIcon: 'time-range', isRange: true },
  { label: '评分', tag: 'el-rate', icon: 'el-icon-star-off', layout: 'colFormItem', tagIcon: 'rate' },
  { label: '滑块', tag: 'el-slider', icon: 'el-icon-minus', layout: 'colFormItem', tagIcon: 'slider' },
  { label: '用户选择', tag: 'flow-user-select', icon: 'el-icon-user', layout: 'colFormItem', tagIcon: 'people' },
  { label: '组织选择', tag: 'flow-org-select', icon: 'el-icon-office-building', layout: 'colFormItem', tagIcon: 'tree' },
  { label: '角色选择', tag: 'flow-role-select', icon: 'el-icon-s-custom', layout: 'colFormItem', tagIcon: 'peoples' }
]

const advancedFieldTemplates = [
  { label: '明细表', tag: 'flow-detail-table', icon: 'el-icon-s-data', layout: 'rowFormItem', tagIcon: 'table' },
  { label: '计算公式', tag: 'flow-formula', icon: 'el-icon-s-grid', layout: 'colFormItem', tagIcon: 'formula' },
  { label: '流水号', tag: 'flow-serial-number', icon: 'el-icon-tickets', layout: 'colFormItem', tagIcon: 'serial' },
  { label: '关联审批单', tag: 'flow-related-approval', icon: 'el-icon-link', layout: 'colFormItem', tagIcon: 'link' },
  { label: '手写签名', tag: 'flow-signature', icon: 'el-icon-edit', layout: 'colFormItem', tagIcon: 'sign' },
  { label: '附件上传', tag: 'el-upload', icon: 'el-icon-upload2', layout: 'colFormItem', tagIcon: 'upload' },
  { label: '图片上传', tag: 'el-upload', icon: 'el-icon-picture', layout: 'colFormItem', tagIcon: 'image', listType: 'picture-card' },
  { label: '网页iframe', tag: 'flow-iframe', icon: 'el-icon-monitor', layout: 'colFormItem', tagIcon: 'iframe' },
  { label: '分割线', tag: 'el-divider', icon: 'el-icon-minus', layout: 'colFormItem', tagIcon: 'divider' },
  { label: '关联表单', tag: 'flow-related-form', icon: 'el-icon-document-copy', layout: 'colFormItem', tagIcon: 'form' },
  { label: '折叠面板', tag: 'el-collapse', icon: 'el-icon-arrow-right', layout: 'rowFormItem', tagIcon: 'collapse' },
  { label: '分栏布局', tag: 'el-row', icon: 'el-icon-s-operation', layout: 'rowFormItem', tagIcon: 'column' },
  { label: '卡片', tag: 'el-card', icon: 'el-icon-postcard', layout: 'rowFormItem', tagIcon: 'card' },
  { label: '自定义表单', tag: 'flow-custom-form', icon: 'el-icon-setting', layout: 'colFormItem', tagIcon: 'custom' }
]

function createDefaultProps(template) {
  const base = {
    label: template.label,
    tag: template.tag,
    tagIcon: template.tagIcon || '',
    icon: template.icon,
    layout: template.layout || 'colFormItem',
    span: 24,
    labelWidth: null,
    placeholder: '请输入',
    defaultValue: undefined,
    required: false,
    disabled: false,
    regList: [],
    changeTag: false
  }
  if (template.type) base.type = template.type
  if (template.isRange) base.isRange = template.isRange
  if (template.listType) base['list-type'] = template.listType
  // Select/Radio/Checkbox need options
  if (['el-select', 'el-radio-group', 'el-checkbox-group'].includes(template.tag)) {
    base.options = [{ label: '选项一', value: 1 }, { label: '选项二', value: 2 }]
    base.placeholder = '请选择'
    base.style = { width: '100%' }
    base.clearable = true
    if (template.tag === 'el-checkbox-group') base.defaultValue = []
    if (template.tag === 'el-select' && template.multiple) base.defaultValue = []
  }
  if (template.tag === 'el-switch') {
    base.defaultValue = false
    base['active-value'] = true
    base['inactive-value'] = false
  }
  if (template.tag === 'el-rate') {
    base.defaultValue = 0
    base.max = 5
  }
  if (template.tag === 'el-slider') {
    base.defaultValue = 0
    base.min = 0
    base.max = 100
    base.step = 1
  }
  if (template.tag === 'el-input-number') {
    base.min = undefined
    base.max = undefined
    base.step = 1
    base['controls-position'] = 'right'
  }
  if (template.tag === 'el-date-picker') {
    base.format = 'yyyy-MM-dd'
    base['value-format'] = 'yyyy-MM-dd'
    base.placeholder = '请选择'
    base.style = { width: '100%' }
    if (template.type === 'daterange') {
      base['range-separator'] = '至'
      base['start-placeholder'] = '开始日期'
      base['end-placeholder'] = '结束日期'
    }
  }
  if (template.tag === 'el-time-picker') {
    base.format = 'HH:mm:ss'
    base['value-format'] = 'HH:mm:ss'
    base.placeholder = '请选择'
    base.style = { width: '100%' }
    if (template.isRange) {
      base['is-range'] = true
      base['range-separator'] = '至'
      base['start-placeholder'] = '开始时间'
      base['end-placeholder'] = '结束时间'
    }
  }
  if (template.tag === 'el-upload') {
    base.action = '#'
    base['list-type'] = template.listType || 'text'
    base['auto-upload'] = false
    base.buttonText = '点击上传'
    base.multiple = false
  }
  // Row containers
  if (template.layout === 'rowFormItem') {
    base.children = []
    base.gutter = 15
    base.componentName = template.label
  }
  return base
}

export default {
  name: 'FormDesigner',
  components: { draggable, DraggableItem },
  props: {
    formJson: { type: String, default: '' }
  },
  data() {
    return {
      leftTab: 'components',
      rightTab: 'component',
      basicFields: basicFieldTemplates,
      advancedFields: advancedFieldTemplates,
      drawingList: [],
      activeId: null,
      activeData: null,
      formConf: {
        formRef: 'elForm',
        formModel: 'formData',
        size: 'small',
        labelPosition: 'right',
        labelWidth: 100,
        formRules: 'rules',
        gutter: 15,
        disabled: false,
        span: 24,
        formBtns: false
      }
    }
  },
  created() {
    if (this.formJson) {
      try {
        const parsed = JSON.parse(this.formJson)
        this.drawingList = parsed.drawingList || []
        if (parsed.formConf) Object.assign(this.formConf, parsed.formConf)
        idGlobal = this.drawingList.reduce((max, item) => Math.max(max, item.formId || 0), idGlobal) + 1
      } catch (e) {
        // ignore parse error
      }
    }
  },
  methods: {
    cloneItem(template) {
      const clone = createDefaultProps(template)
      clone.formId = ++idGlobal
      clone.renderKey = clone.formId + '_' + Date.now()
      return clone
    },
    addItem(template) {
      const item = this.cloneItem(template)
      this.drawingList.push(item)
      this.activeItem(item)
    },
    activeItem(item) {
      this.activeData = item
      this.activeId = item.formId
    },
    clearActive() {
      this.activeData = null
      this.activeId = null
    },
    copyItem(item, parent) {
      const clone = JSON.parse(JSON.stringify(item))
      clone.formId = ++idGlobal
      clone.renderKey = clone.formId + '_' + Date.now()
      const list = parent || this.drawingList
      const idx = list.indexOf(item)
      list.splice(idx + 1, 0, clone)
      this.activeItem(clone)
    },
    deleteItem(index, parent) {
      const list = parent || this.drawingList
      if (this.activeId === list[index].formId) {
        this.activeData = null
        this.activeId = null
      }
      list.splice(index, 1)
    },
    onPropChange() {
      // Force reactive update
      this.$forceUpdate()
    },
    addOption() {
      if (this.activeData && this.activeData.options) {
        const len = this.activeData.options.length + 1
        this.activeData.options.push({ label: '选项' + len, value: len })
      }
    },
    removeOption(i) {
      if (this.activeData && this.activeData.options) {
        this.activeData.options.splice(i, 1)
      }
    },
    getFormData() {
      return JSON.stringify({
        drawingList: this.drawingList,
        formConf: this.formConf
      })
    },
    isNoDefaultValue(tag) {
      return ['el-checkbox-group', 'el-upload', 'el-date-picker', 'el-time-picker',
        'flow-detail-table', 'flow-formula', 'flow-serial-number', 'flow-related-approval',
        'flow-signature', 'flow-iframe', 'flow-related-form', 'flow-custom-form',
        'el-divider', 'el-collapse', 'el-card', 'el-row'].includes(tag)
    }
  }
}
</script>

<style scoped>
.form-designer {
  display: flex;
  height: 100%;
  background: #f5f5f5;
}
.left-board {
  width: 260px;
  background: #fff;
  border-right: 1px solid #e8e8e8;
  flex-shrink: 0;
}
.left-scrollbar {
  height: 100%;
}
.components-list {
  padding: 0 12px;
}
.components-title {
  font-size: 13px;
  color: #999;
  padding: 12px 0 6px;
  font-weight: 500;
}
.components-draggable {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
  padding-bottom: 12px;
}
.components-item {
  padding: 8px 6px;
  background: #f5f7fa;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  cursor: move;
  transition: all 0.2s;
  text-align: center;
}
.components-item:hover {
  border-color: #1890FF;
  background: #e6f7ff;
}
.components-body {
  font-size: 12px;
  color: #666;
}
.components-body i {
  font-size: 16px;
  display: block;
  margin-bottom: 4px;
  color: #1890FF;
}
.template-tip {
  text-align: center;
  color: #999;
  padding: 40px 0;
}
.center-board {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.center-scrollbar {
  flex: 1;
  padding: 16px;
}
.canvas-area {
  min-height: 100%;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
}
.drawing-board {
  min-height: 200px;
}
.empty-tip {
  text-align: center;
  color: #bbb;
  padding: 80px 0;
  font-size: 14px;
}
.right-board {
  width: 280px;
  background: #fff;
  border-left: 1px solid #e8e8e8;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
}
.right-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.right-scrollbar {
  padding: 0 12px;
}
.option-list {
  width: 100%;
}
.option-row {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 4px;
}
.option-del {
  cursor: pointer;
  color: #f56c6c;
}
</style>
