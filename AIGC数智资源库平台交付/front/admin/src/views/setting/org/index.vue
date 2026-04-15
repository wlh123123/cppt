<script setup>
import router from '@/router'

// 页面标签
const tabs = [
  {label: '学校架构', value: 'orgTeacher'},
  {label: '学生架构', value: 'orgStudent'},
  {label: '基本信息', value: 'orgBasic'}
]

// 当前选中标签
const name = useRoute().name || 'orgTeacher'
const tab = ref(name)

// 切换页面
const change = (name) => {
  tab.value = name
  router.replace({ name })
}
</script>

<template>
  <s-page tight>
    <template #header>
      <t-tabs v-model="tab" :list="tabs" @change="change" />
      <!-- <s-page-header v-model="tab" :tabs="tabs" @change="change" /> -->
    </template>

    <router-view />
  </s-page>
</template>
