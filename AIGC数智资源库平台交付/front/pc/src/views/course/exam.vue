<script setup>
import fuzzy from '@/utils/fuzzy'
import theme from '@/theme'
import router from '@/router'
import Logo from '@/assets/logo.svg'
import { PhPaperPlaneTilt } from '@phosphor-icons/vue'
import { useRouteParams } from '@vueuse/router'
import { useUserStore, useGlobalStore } from '@/store'
import useHomeworkApi from '@/api/homework'

import QuestionView from './components/question.vue'

// 是否微课
const isLesson = useRoute().name == 'LessonExam' ? 1 : null
provide('lesson', isLesson)

const { userInfo, checkUser, isStudent } = useUserStore()

let api = null

// 课程信息
const course = ref()

// 课程ID
const courseId = ref()
// 目录ID
const categoryId = ref()
// 作业ID
const homeworkId = ref()
// 作业详情
const homework = ref()
// 作业题目
const questions = computed(() => homework.value?.questions || [])
// 总题目数量
const total = computed(() => questions.value?.length || 0)
// 当前答题序号
const index = ref(0)

// 初始化加载
onMounted(() => {
  // 当前路径参数
  const path = useRouteParams('path')
  // 路径解密，包含 { courseId, categoryId, homeworkId }
  const params = fuzzy.decrypt(toValue(path))
  courseId.value = params.courseId
  categoryId.value = params.categoryId
  homeworkId.value = params.homeworkId

  api = useHomeworkApi(homeworkId.value, courseId.value, categoryId.value)

  // 记录足迹
  useUserStore().track({
    courseId: courseId.value,
    catalogId: categoryId.value,
    homeworkId: homeworkId.value
  })
})

// 侦听作业ID
watch(homeworkId, (id) => {
  if (id && courseId.value && categoryId.value) {
    api.get().then(e => {
      console.log(e)
      homework.value = e
    }).catch(error => {
      showError('温馨提示', error || '抱歉，你不是本次测验的学生！')
    })
  }
}, { immediate: true })

// 开始作业
const start = () => {
  api.get().then(e => {
    index.value = 1
    homework.value = e
  })
}

// 提交作业
const submit = () => {
  const data = toValue(questions)
  // 作答的题目统计
  const total = data.length
  const answerd = data.filter(e => e.hasAnswer)?.length || 0
  const notAnswerd = total - answerd

  useGlobalStore().modal.confirm({
    title: '提交作业',
    content: () => h('div', [
      (notAnswerd > 0 ? h('div', {style: {color: theme.token.red, margin: '12px 0'}}, `注意：你还有${notAnswerd}个题目未作答`) : null),
      h('div', '你确定提交作业吗？'),
    ]),
    icon: () => h('img', { src: Logo, class: 'anticon', width: '22px' }),
    okText: '确定提交',
    okButtonProps: {
      danger: true,
    },
    onOk: () => {
      return api.submit(homework.value.submissionId, data).then(e => {
        showError('提交作业', '提交成功，请返回课程继续学习')
      }).catch(error => {
        showError('温馨提示', error || '抱歉，你不是本次测验的学生！')
      })
    }
  })
}

const showError = (title, content) => {
  useGlobalStore().modal.success({
    title, content,
    icon: () => h('img', { src: Logo, class: 'anticon', width: '22px' }),
    okText: '返回课程',
    width: 400,
    onOk: () => {
      router.replace({
        name: isLesson ? 'LessonDetail' : 'CourseDetail',
        params: {path: fuzzy.encrypt(courseId.value)}
      })
    }
  })
}
</script>

<template>
  <div class="page-exam">
    <page-content v-if="homework?.homeworkId" width="340px" tight reverse>
      <div v-if="index" class="exam-questions">
        <question-view ref="question" v-model="questions[index-1]" :index="index" :total="questions.length" />
        <div class="exam-questions-bottom">
          <a-button type="default" v-if="index > 1" @click="index = index - 1">
            <template #icon><ph-arrow-fat-lines-left weight="fill" class="anticon" /></template>
            <span>上一题</span>
          </a-button>
          <a-button v-if="index < questions.length" @click="index = index + 1" type="primary">
            <template #icon><ph-arrow-fat-lines-right weight="fill" class="anticon" /></template>
            <span>下一题</span>
          </a-button>
        </div>
      </div>
      <div class="exam-start" v-else>
        <a-typography-title :level="5">{{ homework.homeworkTitle }}</a-typography-title>
        <a-typography-paragraph v-if="homework.homeworkContent">{{ homework.homeworkContent }}</a-typography-paragraph>
        <a-typography-text>共 {{ questions.length }} 道题，满分 {{ homework.totalScore }} 分</a-typography-text>
        <a-button type="primary" size="large" @click="start()">
          <template #icon><ph-book-open-text weight="fill" class="anticon" /></template>
          <span>开始本次作业</span>
        </a-button>
      </div>

      <template v-if="index" #sider>
        <div class="homework">
          <h5>{{ homework.homeworkTitle }}</h5>
          <div class="sider">
            <a-typography-text>共 {{ questions.length }} 道题，满分 {{ homework.totalScore }} 分</a-typography-text>
            <a-space size="small" align="center" class="sider-header">
              <a-tag color="processing"></a-tag>
              <a-typography-text type="secondary">已做</a-typography-text>
              <a-tag color="default"></a-tag>
              <a-typography-text type="secondary">未做</a-typography-text>
              <a-tag color="#4F46E5"></a-tag>
              <a-typography-text type="secondary">当前题目</a-typography-text>
            </a-space>
            <a-space size="small" align="center" wrap>
              <template v-for="(question, idx) in questions">
                <a @click="index = idx+1">
                  <a-tag v-if="index == idx+1" color="#4F46E5">{{ idx+1 }}</a-tag>
                  <a-tag v-else :color="question.hasAnswer ? 'processing' : 'default'">{{ idx+1 }}</a-tag>
                </a>
              </template>
            </a-space>
          </div>
          <div class="homework-footer">
            <a-typography-text type="warning">
              <ph-warning-circle class="anticon" />
              <span>请认真检查后再提交作业</span>
            </a-typography-text>
            <a-button type="primary" :disabled="!isStudent" @click="submit()">
              <template #icon><ph-paper-plane-tilt weight="fill" class="anticon" /></template>
              <span>提交作业</span>
            </a-button>
          </div>
        </div>
      </template>
    </page-content>
  </div>
</template>

<style lang="less" scoped>
.page-exam {
  flex: 1;
  padding: 0 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;

  .exam-start {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 0 60px;
  }
  .exam-questions {
    height: 100%;
    display: flex;
    flex-direction: column;
    gap: 20px;
    padding: 0 20px;
    &-bottom {
      // flex-shrink: 0;
      display: flex;
      align-items: center;
      // justify-content: flex-end;
      gap: 16px;
    }
  }

  .homework {
    height: 100%;
    display: flex;
    flex-direction: column;
    gap: 20px;
    &-footer {
      flex-shrink: 0;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
  }

  .sider {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 16px;

    .ant-tag {
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 2px;
      width: 28px;
      aspect-ratio: 1/1;
      margin: 0;
      padding: 0;

      &.ant-tag-default {
        border: 1px solid var(--aigc-border-color);
        background: white;
      }
      &.ant-tag-processing {
        color: var(--aigc-primary-color);
        border: 1px solid var(--aigc-primary-color);
        background: #EEF2FF;
      }
    }
    &-header {
      .ant-tag {
        width: 12px;
      }
    }
    &-footer {
      margin-top: 2em;
    }
  }
}
</style>