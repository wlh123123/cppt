<script setup>
import { getConfig, setConfig } from '@/api/config'

// 配置数据
const data = ref()

// 表单验证规则
const rules = computed(() => {
  return {
    url: [{ required: true, message: '项目网址不能为空' }],
    college: [{ required: true, message: '参建院校不能为空' }],
    company: [{ required: true, message: '参建企业不能为空' }],
    banner: [{ required: true, message: '首页图片不能为空' }],
    cover: [{
      validator: () => Boolean(data.value?.cover || data.value?.video),
      message: '素材库图片或视频必须上传一个'
    }],
    intro: [{ required: true, message: '专业群介绍不能为空' }],
  }
})

// 读取当前配置
const storageKey = 'homepage'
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
  <s-page title="专业群首页" borderless>
    <t-form v-if="data" ref="form" :data="data" :rules="rules" required-mark-position="right">
      <t-form-item label="项目网址" name="url">
        <t-input v-model="data.url" />
      </t-form-item>
      <t-form-item label="参建院校" name="college">
        <t-input v-model="data.college" />
      </t-form-item>
      <t-form-item label="参建企业" name="company">
        <t-input v-model="data.company" />
      </t-form-item>
      <t-form-item label="负责人" name="contacts">
        <t-input v-model="data.contacts" />
      </t-form-item>
      <t-form-item label="首页图片" name="banner">
        <s-upload-file v-model="data.banner" placeholder="上传首页图片" tips="标准尺寸是1920*300" />
      </t-form-item>
      <t-form-item label="资源库图片" name="cover">
        <s-upload-file v-model="data.cover" placeholder="上传素材库图片" />
      </t-form-item>
      <t-form-item label="资源库视频" name="video">
        <s-upload-file v-model="data.video" type="video" title="上传素材库视频" tips="素材库视频优先级高于素材库图片" />
      </t-form-item>

      <t-form-item label="资源库简介" name="intro">
        <s-editor v-model="data.repository" simple />
      </t-form-item>
      <!-- <t-form-item label="专业群名称" name="major">
        <t-input v-model="data.major" />
      </t-form-item> -->
      <t-form-item label="专业群简介" name="intro">
        <s-editor v-model="data.intro" simple />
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
