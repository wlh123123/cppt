<script setup>
import _ from 'lodash'
import CourseForm from '../components/form.vue'
import useCourse from '../index'

// 课程基础数据
const detail = inject('course')
const courseId = detail.value?.courseId
const course = toRef({ ...detail.value})

// 提交保存
const form = useTemplateRef('form')
const submitting = ref(false)
const onSubmit = async () => {
  submitting.value = true
  if (true === await form?.value.validate()) {
    const data = _.pick(course.value, [
      'courseCategory',
      'courseName',
      'courseCover',
      'promoVideo',
      'startDate',
      'endDate',
      'creditSetting',
      'creditHoursSetting',
      'publicSetting',
      'resourcePermission',
      'allowViewAfterEnd',
    ])

    // 公开范围
    if (data.publicSetting == 1) {
      data.publicSettingIds = course.value?.publicSettingIds?.map(e => e.id)
    } else {
      data.publicSettingIds = []
    }

    // 传空覆盖封面，不为空是会保留原来的
    data.courseCover = data.courseCover || ''
    data.promoVideo = data.promoVideo || ''

    // 更新课程
    await useCourse().update(courseId, data)
  }
  submitting.value = false
}
</script>

<template>
  <s-page>
    <div>
      <course-form ref="form" v-model="course" />
    </div>

    <template #bottom>
      <div class="page-bottom">
        <t-button theme="primary" :loading="submitting" @click="onSubmit">保存</t-button>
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
