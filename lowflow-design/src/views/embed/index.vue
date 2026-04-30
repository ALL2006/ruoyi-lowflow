<script setup lang="ts">
import FlowDesign from '@/views/flowDesign/index.vue'
import type { Field } from '@/components/Render/type'
import type { FlowNode, StartNode, EndNode } from '@/views/flowDesign/nodes/type'
import { ElMessage } from 'element-plus'

const process = ref<FlowNode>({
  id: 'root',
  pid: undefined,
  type: 'start',
  name: '发起人',
  executionListeners: [],
  formProperties: [],
  next: {
    id: 'end',
    pid: 'root',
    type: 'end',
    name: '流程结束',
    executionListeners: [],
    next: undefined
  } as EndNode
} as StartNode)

const fields = ref<Field[]>([])
const readOnly = ref(false)

// postMessage 通信：接收父页面指令
window.addEventListener('message', (event: MessageEvent) => {
  if (event.origin !== window.location.origin) return
  const { type, data } = event.data || {}
  switch (type) {
    case 'loadProcess':
      if (data?.process) process.value = data.process
      if (data?.fields) fields.value = data.fields
      if (data?.readOnly !== undefined) readOnly.value = data.readOnly
      break
    case 'setReadOnly':
      readOnly.value = data
      break
    case 'getProcess':
      sendToParent('processData', { process: process.value, fields: fields.value })
      break
  }
})

function sendToParent(type: string, data: any) {
  // Vue 3 Proxy 对象无法被 structured clone 序列化，必须先转成纯对象
  const plain = JSON.parse(JSON.stringify(data ?? {}))
  window.parent.postMessage({ type, data: plain }, window.location.origin)
}

function handleSave() {
  sendToParent('save', { process: process.value, fields: fields.value })
}

function handleDeploy() {
  sendToParent('deploy', { process: process.value, fields: fields.value })
}

// 通知父页面设计器已就绪
onMounted(() => {
  sendToParent('ready', {})
})
</script>

<template>
  <FlowDesign :process="process" :fields="fields" :readOnly="readOnly">
    <el-button type="primary" icon="Check" @click="handleSave">保存</el-button>
    <el-button type="success" icon="Upload" @click="handleDeploy">部署</el-button>
  </FlowDesign>
</template>

<style scoped>
:deep(.flow-design) {
  height: 100vh;
}
</style>
