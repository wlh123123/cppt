<script setup>
import { useGlobalStore, useUserStore } from '@/store'
import { getUserInfo } from '@/api/user'
import { download } from '@/api/common'

const props = defineProps({
  resourceId: [String, Number],
  name: String,
  type: { type: String, default: 'text' }
})

const loading = ref(false)
const disabled = ref(false)
const downloadResource = () => {
  loading.value = true
  disabled.value = true
  getUserInfo().then(() => {
    return download(props.resourceId, props.name).catch(e => {
      useGlobalStore().message.success('下载失败，请稍后再试')
    })
  }).finally(() => loading.value = false)
}
</script>

<template>
  <a-tooltip title="下载">
    <a-button :type="type" shape="circle" @click.prevent="downloadResource()" :loading="loading" v-bind="$attrs">
      <template #icon><ph-download-simple class="anticon" /></template>
    </a-button>
  </a-tooltip>
</template>
