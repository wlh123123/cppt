<script setup>
import QuestionView from './components/question-preview.vue'
import useHomework from './index'

// 使用组件功能接口，操作成功更新表格
const api = useHomework()

const homework = ref({})
const questions = ref([])

// 路由判断，不传id是新增
const route = useRoute()
const { id } = route.params
if (id) {
  // 作业详情
  api.find(id).then(e => {
    homework.value = e
    questions.value = e?.questions
  })
}
</script>

<template>
  <s-page v-if="homework" :title="homework.homeworkTitle" nav-back>
    <!-- <template #header>
      <t-breadcrumb>
        <t-breadcrumb-item :to="{name: 'Homework'}">作业库</t-breadcrumb-item>
        <t-breadcrumb-item max-width="500">{{ homework.homeworkTitle }}</t-breadcrumb-item>
      </t-breadcrumb>
    </template> -->

    <div class="preivew">
      <div class="homework">
        <h3>{{ homework.homeworkTitle }}</h3>
        <s-text v-html="homework.homeworkContent" theme="secondary"></s-text>
        <div class="description">
          共 {{ questions.length }} 道题，满分 {{ homework.totalScore }} 分
        </div>
      </div>

      <div class="questions">
        <template v-for="(question,index) in questions">
          <question-view
            :data="question"
            :index="index+1"
            borderless
            preview />
        </template>
      </div>
    </div>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  .preivew {
    width: 80%;
    max-width: 1200px;
    margin: 0 auto;
    padding-bottom: 20px;

    .homework {
      display: flex;
      flex-direction: column;
      gap: 6px;
      text-align: center;
      padding: 20px;
    }

    .description {
      padding-bottom: 8px;
      color: var(--td-text-color-secondary);
    }
  }
}
</style>
