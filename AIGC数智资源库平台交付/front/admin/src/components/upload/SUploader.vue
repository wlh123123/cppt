<script setup>
import { storeToRefs } from 'pinia'
import { useEventBus } from '@vueuse/core'
import { useUploadStore } from '@/store'
import { useDraggable } from '@vueuse/core'
import { NotifyPlugin } from 'tdesign-vue-next'
import { PhCloudArrowUp } from '@phosphor-icons/vue'

// const floatBtn = useTemplateRef('uploadButton')
// useDraggable(floatBtn, { preventDefault: true })
const visible = ref(false)

const eBus = useEventBus('uploader')

const uploadStore = useUploadStore()
const { uploading, uploaded, isUploading } = storeToRefs(uploadStore)
watch(isUploading, (processing) => {
  if (!processing) {
    const total = uploaded.value.length
    const success = uploaded.value.filter(e => e.uploaded).length
    
    let message = `成功上传${success}个文件`
    if (total > success) {
      message += `，失败${total - success}个。`
    }

    NotifyPlugin.success({
      title: '上传完成',
      content: message + '，记录可在“我的上传”中查看',
      closeBtn: true
    })
    
    // 关闭组件
    // uploadStore.close()
    // 广播事件
    eBus.emit('ok')
  }
})
</script>

<template>
  <t-tag
    v-if="isUploading"
    ref="uploadButton"
    theme="primary"
    variant="light"
    size="large"
    class="upload-button"
    @click="visible = true"
  >
    <template #icon >
      <t-loading size="small" text="文件上传中" inherit-color></t-loading>
    </template>

    <!-- 上传进度 -->
    <t-drawer
      v-model:visible="visible"
      attach="body"
      header="文件上传器"
      :footer="false"
      :close-btn="true">
      <template v-for="file in uploading">
        <t-progress theme="line" :percentage="file.percent" />
        <div>{{ file.file.name }}</div>
      </template>
      <template v-for="(file,index) in uploaded">
        <t-progress theme="line" :status="file.success?'success':'error'" :percentage="100" />
        <div>
          <span>{{ file.file.name }} &nbsp;</span>
          <t-link v-if="!file.success" theme="primary" @click="uploadStore.retry(index)">重试</t-link>
        </div>
      </template>
    </t-drawer>
  </t-tag>
  <!-- <t-progress theme="circle" :percentage="30" :size="'small'" /> -->
  <!-- <t-sticky-tool    v-if="isUploading"

    v-if="isUploading"
    ref="float-button"
    shape="round"
    type="compact"
    placement="right-top"
  >
    <t-sticky-item label="上传进度">
      <template #icon>
        <ph-tray-arrow-up weight="bold" class="t-icon" />
      </template>
    </t-sticky-item>
  </t-sticky-tool> -->
</template>

<style lang="less" scoped>
.upload-button {
  cursor: pointer;
  top: .5em;
  right: 5em;
  position: fixed;
  z-index: 1;
}
</style>
