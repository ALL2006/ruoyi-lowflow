<template>
  <div class="icon-color-picker">
    <div class="icon-preview" :style="{ backgroundColor: color }">
      <i :class="'el-icon-' + icon" />
    </div>
    <el-popover placement="bottom-start" width="300" trigger="click">
      <div class="icon-list">
        <div
          v-for="item in iconList"
          :key="item"
          class="icon-item"
          :class="{ active: icon === item }"
          @click="selectIcon(item)"
        >
          <i :class="'el-icon-' + item" />
        </div>
      </div>
      <el-button slot="reference" size="small">选择图标</el-button>
    </el-popover>
    <el-color-picker v-model="color" size="small" @change="onColorChange" />
  </div>
</template>

<script>
export default {
  name: 'IconColorPicker',
  props: {
    icon: { type: String, default: 'user' },
    iconColor: { type: String, default: '#1890FF' }
  },
  data() {
    return {
      currentIcon: this.icon,
      color: this.iconColor,
      iconList: [
        'user', 'setting', 'document', 's-order', 's-claim', 'tickets',
        's-custom', 's-platform', 'data-line', 'collection', 'star-off',
        'files', 'notebook-2', 'date', 'time', 'coordinate',
        'picture', 'upload', 'phone', 'message', 'bell',
        'chat-dot-round', 'finished', 'stamp', 's-cooperation',
        's-check', 's-flag', 's-tools', 's-management',
        's-goods', 's-shop', 's-data', 's-marketing',
        's-operation', 's-finance', 's-comment', 's-order'
      ]
    }
  },
  watch: {
    icon(val) {
      this.currentIcon = val
    },
    iconColor(val) {
      this.color = val
    }
  },
  methods: {
    selectIcon(item) {
      this.currentIcon = item
      this.$emit('update:icon', item)
      this.$emit('change', { icon: item, color: this.color })
    },
    onColorChange(val) {
      this.$emit('update:iconColor', val)
      this.$emit('change', { icon: this.currentIcon, color: val })
    }
  }
}
</script>

<style scoped>
.icon-color-picker {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}
.icon-preview {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
}
.icon-list {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 6px;
  max-height: 200px;
  overflow-y: auto;
}
.icon-item {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.2s;
}
.icon-item:hover {
  border-color: #1890FF;
  color: #1890FF;
}
.icon-item.active {
  border-color: #1890FF;
  background-color: #e6f7ff;
  color: #1890FF;
}
</style>
