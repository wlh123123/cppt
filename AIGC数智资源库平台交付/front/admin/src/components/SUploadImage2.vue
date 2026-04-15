<script setup>
import { useUploadApi } from '@/api/repository'

const model = defineModel()

const props = defineProps({
  multiple: Boolean,
  width: { type: String, default: '300px'},
})

// 文件列表
const files = computed(() => {
  const images = Array.isArray(model.value) ? model.value : (model.value ? [model.value] : [])
  return images?.map(e => ({ url: e, status: 'success' }))
})

// 上传文件
const upload = (file) => {
  return useUploadApi().uploadImage(file.raw).then(url => {
    model.value = url
    return { status: 'success', response: { url } }
  }).catch(e => {
    return { status: 'fail', error: '上传失败' }
  })
}
</script>

<template>
  <t-upload
    :files="files"
    :request-method="upload"
    accept="image/*"
    theme="image"
    auto-upload
    :multiple="multiple"
    @remove="model = null"
    :style="{ width }" />
</template>

<style lang="less" scoped>
:deep(.t-upload__card-content) {
  width: 100% !important;
  height: auto !important;
  min-width: 80px;
  img { display: block }
}
</style>
