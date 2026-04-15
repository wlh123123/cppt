<script setup>
import { MessagePlugin } from 'tdesign-vue-next'
import useCourseHomeworkApi from '@/api/course/homework'

const props = defineProps({
  courseId: Number,
  categoryId: Number
})

// 课程目录作业设置接口
let api = null

// 加载作业设置
const load = () => {
  api = useCourseHomeworkApi(props.courseId, props.categoryId)
  api.getSetting().then(e => data.value = e.data)
}

// 表单数据
const data = ref({})
const rules = {
  remain: [{
    validator: () => (!Boolean(data.value?.remindBeforeEndEnabled) || Boolean(data.value?.remindBeforeEndHours)),
      message: '请填写小时数'
  }, {
    validator: () => (!Boolean(data.value?.remindIntervalEnabled) || Boolean(data.value?.remindIntervalHours)),
    message: '请填写小时数'
  }],
  redo: [{
    validator: () => (!Boolean(data.value?.allowRedoBeforeDeadline) || Boolean(data.value?.redoTimes)),
    message: '请填写次数'
  }]
}

// 保存作业设置
const saving = ref(false)
const form = useTemplateRef('form')
const save = async () => {
  if (true !== await form.value.validate()) throw undefined;

  const value = data.value
  const formData = {
    homeworkAllowRedoBeforeDeadline: value.allowRedoBeforeDeadline ? 1 : 0,
    homeworkAllowResubmission: value.allowResubmission ? 1 : 0,
    homeworkAllowViewAnswersBeforeGrade: value.allowViewAnswersBeforeGrade ? 1 : 0,
    homeworkAllowViewScore: value.allowViewScore ? 1 : 0,
    homeworkBestScoreHighest: value.bestScoreHighest ? 1 : 0,
    homeworkDeadline: value.deadline,
    homeworkPassingScore: value.passingScore || 0,
    homeworkRedoTimes: value.redoTimes || 0,
    homeworkRemindBeforeEndEnabled: value.remindBeforeEndEnabled ? 1 : 0,
    homeworkRemindBeforeEndHours: value.remindBeforeEndHours || 0,
    homeworkRemindIntervalEnabled: value.remindIntervalEnabled ? 1 : 0,
    homeworkRemindIntervalHours: value.remindIntervalHours || 0,
    homeworkShowCorrectnessOnRedo: value.showCorrectnessOnRedo ? 1 : 0,
    homeworkShuffleQuestions: value.shuffleQuestions ? 1 : 0,
  }

  saving.value = true
  await api.setSetting(formData).then(e => {
    e.message && MessagePlugin.success(e.message)
  })
  saving.value = false
}

// 目录切换
watch(() => props.categoryId, id => id && load(), { immediate: true })
</script>
<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="left" required-mark-position="right" scroll-to-first-error="smooth">
    <h4>作业设置</h4>
    <t-form-item label="截止时间" name="deadline">
      <!-- <t-date-picker enable-time-picker allow-input clearable /> -->
      <t-date-picker v-model="data.deadline" clearable />
    </t-form-item>
    <!-- 任务对象：homeworkTaskUnit -->
    <t-form-item label="允许补交" name="allowResubmission">
      <s-checkbox v-model="data.allowResubmission">允许学生补交</s-checkbox>
    </t-form-item>
    <t-form-item label="作业提醒" name="remain">
      <t-space :size="6" direction="vertical">
        <s-checkbox v-model="data.remindBeforeEndEnabled">
          <span>作业结束前</span>
          <t-input-number v-model="data.remindBeforeEndHours" theme="normal" :min="0" :decimal-places="0" align="center" size="small" :input-props="{autoWidth: true}" />
          <span>小时发通知提醒未交学生</span>
        </s-checkbox>
        <s-checkbox v-model="data.remindIntervalEnabled">
          <span>期间每隔</span>
          <t-input-number v-model="data.remindIntervalHours" theme="normal" :min="0" :decimal-places="0" align="center" size="small" auto-width />
          <span>小时发一次通知</span>
        </s-checkbox>
      </t-space>
    </t-form-item>
    <t-form-item label="及格分数" name="passingScore">
      <t-input-number v-model="data.passingScore" theme="normal" :min="0" :decimal-places="0" align="center" />
    </t-form-item>
    <t-form-item label="重做设置" name="redo">
      <t-space :size="6" direction="vertical">
        <s-checkbox v-model="data.allowRedoBeforeDeadline">
          <span>作业截止前允许学生重做</span>
          <t-input-number v-model="data.redoTimes" theme="normal" :min="0" :decimal-places="0" align="center" size="small" auto-width />
          <span>次</span>
        </s-checkbox>
        <s-checkbox v-model="data.bestScoreHighest">
          多次作答取历史最高成绩
        </s-checkbox>
      </t-space>
    </t-form-item>
    <t-form-item label="学生作答设置" name="allowViewAnswersBeforeGrade">
      <t-space direction="vertical">
        <s-checkbox v-model="data.allowViewAnswersBeforeGrade">出成绩前允许查看答案</s-checkbox>
        <s-checkbox v-model="data.allowViewScore">允许学生查看分数</s-checkbox>
        <s-checkbox v-model="data.showCorrectnessOnRedo">学生重做时显示对错</s-checkbox>
      </t-space>
    </t-form-item>
    <t-form-item label="作答要求" help="学生接收到的题目显示顺序不同" name="shuffleQuestions">
      <s-checkbox value="1" v-model="data.shuffleQuestions">题目乱序</s-checkbox>
    </t-form-item>
    <t-form-item>
      <t-button theme="primary" :disabled="saving" @click="save">保存作业设置</t-button>
    </t-form-item>
  </t-form>
</template>

<style lang="less" scoped>
.t-input-number {
  width: auto;
  margin: 0 8px;
}
</style>
