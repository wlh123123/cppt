<script setup>
import CourseForm from '../components/form.vue'
import useCourse from '../index'

// 频道：课程/微课
import { getChannel } from '../channel'
const channel = getChannel()

const data = ref({})

// 提交保存
const form = useTemplateRef('form')
const submitting = ref(false)
const onSubmit = async () => {
  submitting.value = true
  if (true === await form?.value.validate()) {
    await useCourse(channel).create(data.value)
  }
  submitting.value = false
}
</script>

<template>
  <s-page :title="`新建${channel.title}`" nav-back>
    <!-- <template #header>
      <t-breadcrumb>
        <t-breadcrumb-item :to="{name: channel.Courses}">{{channel.title}}管理</t-breadcrumb-item>
        <t-breadcrumb-item>新建{{channel.title}}</t-breadcrumb-item>
      </t-breadcrumb>
    </template> -->

    <div>
      <course-form ref="form" v-model="data" />
    </div>

    <template #bottom>
      <div class="page-bottom">
        <t-button theme="default" variant="base" @click="$router.back()">取消</t-button>
        <t-button theme="primary" :loading="submitting" @click="onSubmit">确认</t-button>
      </div>
    </template>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  .t-form {
    width: 60%;
    max-width: 960px;
    margin: 0 auto;
    padding-bottom: 20px;
  }

  .page-bottom {
    display: flex;
    justify-content: center;
    padding: 20px;
    gap: 12px;
    box-shadow: 0px -1px 2px 0px #17171708;
    box-shadow: 0px -1px 3px 0px #1717170D;
  }
}
</style>
