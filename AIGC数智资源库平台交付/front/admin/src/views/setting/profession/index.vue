<script setup>
import { getConfig, setConfig } from '@/api/config'

// 配置数据
const data = ref()
// 表单验证规则
const rules = computed(() => {
  return {
    banner: [{ required: true, message: '横幅不能为空' }],
  }
})

// 读取当前配置
const storageKey = 'majorgroup'
getConfig(storageKey).then(e => {
  data.value = e
})

// 保存配置
const form = useTemplateRef('form')
const saving = ref(false)
const save = async () => {
  if (true !== await form.value.validate()) return;

  saving.value = true
  setConfig(storageKey, data.value)
    .then(() => {
      MessagePlugin.success('保存成功')
    })
    .finally(() => {
      saving.value = false
    })
}
</script>

<template>
  <s-page title="专业群园地" borderless>
    <t-form v-if="data" ref="form" :data="data" :rules="rules" required-mark-position="right">
      <t-form-item label="横幅" name="banner">
        <s-upload-file v-model="data.banner" placeholder="上传横幅" tips="标准尺寸是1920*300" />
      </t-form-item>
      <t-form-item label="专业介绍" name="files1">
        <s-upload-file v-model="data.files1" type="file" accept=".pdf, .docx" allow-upload-duplicate-file multiple />
      </t-form-item>
      <t-form-item label="专业调研报告" name="files2">
        <s-upload-file v-model="data.files2" type="file" accept=".pdf, .docx" allow-upload-duplicate-file multiple />
      </t-form-item>
      <t-form-item label="人才培养方案" name="files1">
        <s-upload-file v-model="data.files3" type="file" accept=".pdf, .docx" allow-upload-duplicate-file multiple />
      </t-form-item>
      <t-form-item label="课程标准" name="files4">
        <s-upload-file v-model="data.files4" type="file" accept=".pdf, .docx" allow-upload-duplicate-file multiple />
      </t-form-item>
    </t-form>

    <template #bottom>
      <div class="page-bottom">
        <t-button theme="primary" :loading="saving" @click="save()">保存配置</t-button>
      </div>
    </template>
  </s-page>
</template>

<style scoped>
.page-bottom {
  display: flex;
  justify-content: center;
  padding: 20px;
  gap: 12px;
  box-shadow: 0px -1px 2px 0px #17171708;
  box-shadow: 0px -1px 3px 0px #1717170D;
}
</style>
