<script setup>
import router from '@/router'
import { useTable, useConfrimDialog } from '@/composables'
import { submissionColumns } from './constants'
import useQuestionApi from '@/api/question'
// import useHomeworkApi from '@/api/homework'
import useHomework from './index'
// 题目编辑器
import QuestionView from '@/views/exam/homework/components/question.vue'

// // 频道：课程/微课
// import { getChannel } from '../../channel'
// const channel = getChannel()

// 作业操作对象
const route = useRoute()
const api = useHomework()

// 作业详情
const homework = ref()
// 作业题目
const questions = ref()
// 学生答案
const answers = ref()
// 批阅结果
const reviews = ref()
// 评分结果
const submission = ref()
// 获取作业批阅详情
watch(() => route.params.submissionId, (submissionId) => {
  if (submissionId) {
    api.review(submissionId).then(e => {
      const snap = e?.data?.homeworkSnapshot

      homework.value = snap?.meta || {}
      answers.value = api.formatAnswers(snap?.answers)
      reviews.value = api.formatReviews(snap?.review?.questions)
      questions.value = useQuestionApi().formatQuestions(snap?.meta?.questions || [])
      submission.value = e?.data?.submission

      // console.log(answers.value)
      // console.log(reviews.value)
    })
  }
}, { immediate: true })

const focus = ref(0)
watch(focus, (index) => {
  const element = document.getElementById(`review-question-${index}`)
  element?.scrollIntoView({ behavior: 'smooth' })
})

// 分数统计
const scores = ref()
const statistics = ref()
const calcScore = (question, index, key = 'blankSubs') => {
  if (question.type == 'fill') {
    // 填空题
    return {
      questionId: question.id,
      reviewScore: question.options?.reduce((total, e) => total + (e?.reviewScore || 0), 0),
      blankSubs: question.options?.map((o,index) => ({
        subId: o.id,
        reviewScore: o.reviewScore,
      }))
    }
  } else if (question.type == 'material') {
      // 材料题
      const subs = question.questions.map((e,index) => calcScore(e, index, 'subs'))
      return {
        questionId: question.id,
        reviewScore: subs.reduce((total, e) => total + (e?.reviewScore || 0), 0),
        subs,
      }
  } else {
    return {
      questionId: question.id,
      reviewScore: question.reviewScore,
    }
  }
}
// 分数变化时自动统计
watch(questions, () => {
  // 自动合计每道题的分数，特别是填空题和材料题
  scores.value = questions.value?.map((e,index) => calcScore(e, index))

  // 汇总所有题型
  statistics.value = {
    total: questions.value?.length,
    scores: scores.value?.reduce((total, e) => total + e.reviewScore, 0),
  }
}, { deep: true, immediate: true })

// 提交
const saving = ref(false)
const save = async (next = false) => {
  saving.value = true

  const formData = {
    // categoryId: homework.value.categoryId,
    // homeworkTitle: homework.value.homeworkTitle,
    // homeworkContent: homework.value.homeworkContent,
    // totalScore: homework.value.totalScore,
    // totalScore: scores.value.reduce((total, e) => total + e.homeworkScore, 0),
    questions: scores.value
  }

  const result = await api.reviewByStudent(submission.value.submissionId, formData)
  MessagePlugin.success('批阅成功')

  if (next) {
    const params = { reviewStatus: 0, size: 2, page: 1 }
    await useHomework(route.params.courseId, 0, homework.value.homeworkId)
          .loadReviews(params)
          .then(e => {
            const submission = e?.rows?.find(sub => sub.submissionId)
            if (submission) {
              router.replace({
                name: route.name,
                params: {
                  courseId: route.params.courseId,
                  submissionId: submission.submissionId
                }
              })
            } else {
              useConfrimDialog({
                header: '温馨提示',
                body: '未找到更多待批阅作业',
                confirmBtn: '返回',
                cancelBtn: '留着本页',
                width: 350,
                onConfirm: () => {
                  router.back()
                }
              })
            }
          })
  }

  saving.value = false
}
</script>

<template>
  <s-page v-if="homework" :title="`${homework?.homeworkTitle} / ${submission?.studentName}`" class="page-homework-review" nav-back borderless>
    <template #header-extra>
    </template>
    
    <div class="page-homework-review-questions">
      <template v-for="(question,index) in questions" :key="index">
        <question-view
          :id="`review-question-${index}`"
          v-model="questions[index]"
          :answer="answers[question.id] ?? null"
          :review="reviews[question.id] ?? null"
          :index="index+1"
          :focus="focus == index"
          @click="focus = index"
          answered />
      </template>
    </div>

    <template #aside-right>
      <s-page-sider borderless style="width: 320px">
        <div class="question-tags">
          <t-space size="small" align="center" separator="/">
            <span>得分 {{ Number(statistics.scores) || 0 }} 分</span>
            <span>总 {{ homework.totalScore}} 分</span>
          </t-space>

          <div class="question-tags-head">
            <t-tag variant="light-outline" theme="danger"></t-tag>
            <span>未得分</span>
            <t-tag variant="light-outline" theme="warning"></t-tag>
            <span>部分得分</span>
            <t-tag variant="light-outline" theme="success"></t-tag>
            <span>满分</span>
            <t-tag variant="light-outline"></t-tag>
            <span>待批阅</span>
          </div>

          <t-space size="small" align="center" break-line>
            <span v-for="(question,index) in questions" @click="focus = index">
              <t-tag v-if="index == focus" theme="success">{{index+1}}</t-tag>
              <t-tag v-else-if="question.reviewScore === null" variant="light-outline">{{index+1}}</t-tag>
              <t-tag v-else-if="0 === question.reviewScore" variant="light-outline" theme="danger">{{index+1}}</t-tag>
              <t-tag v-else-if="question.homeworkScore > question.reviewScore" variant="light-outline" theme="warning">{{index+1}}</t-tag>
              <t-tag v-else-if="question.homeworkScore <= question.reviewScore" variant="light-outline" theme="success">{{index+1}}</t-tag>
              <t-tag v-else variant="light-outline">{{index+1}}</t-tag>
            </span>
          </t-space>
        </div>

        <template #footer>
          <t-button theme="primary" variant="outline" :loading="saving" @click="save()" style="flex:1">提交</t-button>
          <t-button theme="primary" :loading="saving" @click="save(true)" style="flex:2">提交并批阅下一份</t-button>
        </template>
      </s-page-sider>
    </template>

    <!-- <template #footer>
      <div class="page-homework-review-bottom">
        <t-button theme="primary" variant="outline" :loading="saving" @click="save()">提交</t-button>
        <t-button theme="primary" :loading="saving" @click="save(true)">提交并批阅下一份</t-button>
      </div>
    </template> -->

  </s-page>
</template>

<style lang="less" scoped>
.page-homework-review {
  &-questions {
    padding-bottom: 20px;
  }
  &-bottom {
    display: flex;
    justify-content: center;
    padding: 20px;
    gap: 12px;
    box-shadow: 0px -1px 2px 0px #17171708;
    box-shadow: 0px -1px 3px 0px #1717170D;
    z-index: 2;
  }

  .description {
    padding-bottom: 8px;
    color: var(--td-text-color-secondary);
  }

  .question-tags {
    .t-tag { cursor: pointer }
    &-head {
      display: flex;
      align-items: center;
      font-size: 12px;
      line-height: 1em;
      padding: 16px 0;
      span { padding: 0 8px; }
      .t-tag {
        display: inline-flex;
        width: 14px;
        height: auto;
        padding: 0;
        aspect-ratio: 1/1;
        pointer: initial;
      }
    }
  }
}
</style>
