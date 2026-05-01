<template>
  <div class="flow-design-tab">
    <iframe
      ref="designerIframe"
      :src="iframeSrc"
      frameborder="0"
      style="width: 100%; height: 100%;"
      @load="onIframeLoad"
    />
  </div>
</template>

<script>
import { getDesign } from '@/api/activiti/flowDesign'

export default {
  name: 'FlowDesignTab',
  props: {
    designId: { type: [Number, String], default: null }
  },
  data() {
    return {
      iframeSrc: process.env.BASE_URL + 'lowflow/index.html#/embed'
    }
  },
  mounted() {
    window.addEventListener('message', this.handleMessage)
  },
  beforeDestroy() {
    window.removeEventListener('message', this.handleMessage)
  },
  methods: {
    onIframeLoad() {
      if (this.designId) {
        getDesign(this.designId).then(response => {
          const data = response.data
          if (data.processJson) {
            const processModel = JSON.parse(data.processJson)
            this.$refs.designerIframe.contentWindow.postMessage({
              type: 'loadProcess',
              data: { process: processModel.process, fields: processModel.fields || [] }
            }, window.location.origin)
          }
        })
      }
    },
    handleMessage(event) {
      if (event.origin !== window.location.origin) return
      const { type, data } = event.data || {}
      if (type === 'save') {
        const processJson = JSON.stringify({ process: data.process, fields: data.fields })
        this.$emit('save', processJson)
      } else if (type === 'deploy') {
        const processJson = JSON.stringify({ process: data.process, fields: data.fields })
        this.$emit('save', processJson)
        this.$emit('deploy', processJson)
      }
    }
  }
}
</script>

<style scoped>
.flow-design-tab {
  width: 100%;
  height: 100%;
}
</style>
