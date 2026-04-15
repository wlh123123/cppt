<script setup>
import { storeToRefs } from 'pinia'
import { useSystemStore } from '@/store'

const store = useSystemStore()

// 配置数据
const data = ref(toValue(store.data))

// 表单验证规则
const rules = computed(() => {
  return {
    title: [{ required: true, message: '平台名称不能为空' }],
    // client: [{ required: true, message: '前台地址不能为空' }],
    // portal: [{ required: true, message: '后台地址不能为空' }],
    dashboard: [{ required: true, message: '个人中心地址不能为空' }],
    viewer: [{ required: true, message: '文件预览地址不能为空' }],
  }
})

// 保存配置
const form = useTemplateRef('form')
const saving = ref(false)
const save = async () => {
  if (true !== await form.value.validate()) return;

  saving.value = true

  store.save(data.value).then(() => {
    MessagePlugin.success('保存成功')
  }).finally(() => {
    saving.value = false
  })
}
</script>

<template>
  <s-page title="系统配置" borderless>
    <t-alert theme="error" close-btn="知道了" style="">
      <span>建议在技术人员的配合下更改，否则可能导致系统异常</span>
    </t-alert>

    <t-form v-if="data" ref="form" :data="data" :rules="rules" required-mark-position="right">
      <t-form-item label="平台名称" name="title">
        <t-input v-model="data.title" />
      </t-form-item>
      <t-form-item label="专业群名称" name="major" help="在学生端的页面标题显示，建议多长不超过4个中文字">
        <t-input v-model="data.major" />
      </t-form-item>
      <!-- <t-form-item label="管理员账号" name="admin" help="超级管理员账号，请从组织架构获取">
        <t-input v-model="data.admin" />
      </t-form-item> -->
      <t-form-item label="前台地址" help="后台进入前台的链接地址" name="client">
        <t-input v-model="data.client" />
      </t-form-item>
      <t-form-item label="后台地址" help="前台进入后台的链接地址" name="portal">
        <t-input v-model="data.portal" />
      </t-form-item>
      <!-- <t-form-item label="可视图谱" help="主菜单的可视图谱链接地址" name="graph">
        <t-input v-model="data.graph" />
      </t-form-item> -->
      <t-form-item label="用户中心" help="后台用户中心的链接地址" name="dashboard">
        <t-input v-model="data.dashboard" />
      </t-form-item>
      <t-form-item label="预览地址" name="viewer">
        <t-input v-model="data.viewer" />
        <template #help>文件文档在线预览的地址，详细可访问<a href="https://kkview.cn" target="_blank">kkFileView</a></template>
      </t-form-item>
    </t-form>

    <template #bottom>
      <div class="page-bottom">
        <t-button theme="primary" :loading="saving" @click="save()">保存配置</t-button>
      </div>
    </template>
  </s-page>
</template>

<style lang="less" scoped>
.page-bottom {
  position: relative;
  display: flex;
  justify-content: center;
  padding: 20px;
  gap: 12px;
  box-shadow: 0px -1px 2px 0px #17171708;
  box-shadow: 0px -1px 3px 0px #1717170D;
}
</style>
