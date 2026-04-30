<script>
import draggable from 'vuedraggable'
import render from '@/utils/generator/render'

const layouts = {
  colFormItem(h, element, index, parent) {
    const { activeItem, copyItem, deleteItem } = this.$listeners
    let className = this.activeId === element.formId ? 'drawing-item active-from-item' : 'drawing-item'
    return (
      <el-col span={element.span} class={className}
        nativeOnClick={event => { activeItem(element); event.stopPropagation() }}>
        <el-row gutter={this.formConf.gutter}>
          <el-form-item label-width={element.labelWidth ? `${element.labelWidth}px` : null}
            label={element.label} required={element.required}>
            {this.renderComponent(element)}
          </el-form-item>
        </el-row>
        <div class="drawing-item-actions">
          <span class="drawing-item-copy" title="复制" onClick={event => {
            copyItem(element, parent); event.stopPropagation()
          }}><i class="el-icon-copy-document" /></span>
          <span class="drawing-item-delete" title="删除" onClick={event => {
            deleteItem(index, parent); event.stopPropagation()
          }}><i class="el-icon-delete" /></span>
        </div>
      </el-col>
    )
  },
  rowFormItem(h, element, index, parent) {
    const { activeItem, copyItem, deleteItem } = this.$listeners
    const className = this.activeId === element.formId ? 'drawing-row-item active-from-item' : 'drawing-row-item'
    let child = renderChildren.apply(this, arguments)
    return (
      <el-col span={element.span}>
        <el-row gutter={element.gutter || 15} class={className}
          nativeOnClick={event => { activeItem(element); event.stopPropagation() }}>
          <span class="component-name">{element.label || element.componentName}</span>
          <draggable list={element.children} animation={340} group="formGroup" class="drag-wrapper">
            {child}
          </draggable>
          <div class="drawing-item-actions">
            <span class="drawing-item-copy" title="复制" onClick={event => {
              copyItem(element, parent); event.stopPropagation()
            }}><i class="el-icon-copy-document" /></span>
            <span class="drawing-item-delete" title="删除" onClick={event => {
              deleteItem(index, parent); event.stopPropagation()
            }}><i class="el-icon-delete" /></span>
          </div>
        </el-row>
      </el-col>
    )
  }
}

function renderChildren(h, element, index, parent) {
  if (!Array.isArray(element.children)) return null
  return element.children.map((el, i) => {
    const layout = layouts[el.layout]
    if (layout) return layout.call(this, h, el, i, element.children)
    return null
  })
}

// Custom tags that don't use the standard render
const customTagRenderers = {
  'el-divider': () => <el-divider />
}

export default {
  components: { render, draggable },
  props: ['element', 'index', 'drawingList', 'activeId', 'formConf'],
  render(h) {
    const layout = layouts[this.element.layout]
    if (layout) return layout.call(this, h, this.element, this.index, this.drawingList)
    return null
  },
  methods: {
    renderComponent(element) {
      const self = this
      const customRenderer = customTagRenderers[element.tag]
      if (customRenderer) return customRenderer(self.$createElement, element)
      return <render key={element.renderKey} conf={element} onInput={event => { self.$set(element, 'defaultValue', event) }} />
    }
  }
}
</script>

<style scoped>
.drawing-item {
  position: relative;
  cursor: move;
  padding: 6px 10px;
  margin-bottom: 6px;
  border: 1px dashed transparent;
  border-radius: 4px;
  transition: all 0.2s;
}
.drawing-item:hover {
  border-color: #1890FF;
  background: #f0f9ff;
}
.drawing-item.active-from-item {
  border-color: #1890FF;
  background: #e6f7ff;
}
.drawing-row-item {
  padding: 10px;
  margin-bottom: 6px;
  border: 1px dashed #ccc;
  border-radius: 4px;
  min-height: 60px;
  position: relative;
}
.drawing-row-item.active-from-item {
  border-color: #1890FF;
  background: #e6f7ff;
}
.drawing-row-item .component-name {
  position: absolute;
  top: -1px;
  left: -1px;
  font-size: 12px;
  color: #1890FF;
  background: #e6f7ff;
  padding: 1px 6px;
  border-radius: 0 0 4px 0;
}
.drag-wrapper {
  min-height: 40px;
}
.drawing-item-actions {
  display: none;
  position: absolute;
  right: 4px;
  bottom: 4px;
}
.drawing-item:hover .drawing-item-actions,
.drawing-row-item:hover .drawing-item-actions {
  display: flex;
  gap: 4px;
}
.drawing-item-copy,
.drawing-item-delete {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}
.drawing-item-delete:hover {
  color: #ff4d4f;
  border-color: #ff4d4f;
}
.drawing-item-copy:hover {
  color: #1890FF;
  border-color: #1890FF;
}
</style>
