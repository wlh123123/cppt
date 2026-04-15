<script setup>
import router from '@/router'
import { useSortable } from '@vueuse/integrations/useSortable'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'
import { MessagePlugin } from 'tdesign-vue-next'

// 习题类型
import { types } from '../questions/constants'

import useHomeworkApi from '@/api/homework'
// 题目编辑器
import QuestionView from './components/question.vue'
// 排序选择器
import SortView from './components/sort.vue'
// 题目选择器
import QuestionForm from '../questions/index.vue'

// 数据接口
const api = useHomeworkApi()

// 作业详情和题目列表
const homework = ref()
const questions = ref()
provide('homework', homework)

// 初始化数据
onMounted(() => {
  const { id } = useRoute().params

  if (id) {
    // 获取作业详情
    api.find(id).then(e => {
      homework.value = e
      questions.value = e?.questions
    })
  } else {
    router.back()
  }
})

// 材料题
const addQuestion = (random = false) => {
  useConfrimDialog({
    header: random ? '系统抽题' : '添加题目',
    form: QuestionForm,
    formOptions: { popup: true, canChooseMaterial: true, random },
    width: 720,
    onConfirm: (result) => {
      const exsits = questions.value.map(e => e.id)
      result.forEach(e => {
        if (!exsits.includes(e.id)) {
          e.homeworkScore = e.score
          questions.value.push(e)
        }
      })
    }
  })
}

// 分数统计
const scores = ref()
const statistics = ref()
const calcScore = (question, index, key = 'questionId') => {
  if (question.type == 'fill') {
    const doggy = key == 'questionId' ? 'subs' : 'blankSubs'
    // 填空题
    return {
      questionId: question.id,
      homeworkScore: question.options?.reduce((total, e) => total + e.homeworkScore, 0),
      homeworkOrder: index,
      [doggy]: question.options?.map((o,index) => ({
        subId: o.id,
        homeworkOrder: index,
        homeworkScore: o.homeworkScore,
      }))
    }
  } else if (question.type == 'material') {
      // 材料题
      const subs = question.questions.map((e,index) => calcScore(e, index, 'subId'))
      return {
        [key]: question.id,
        homeworkScore: subs.reduce((total, e) => total + e.homeworkScore, 0),
        homeworkOrder: index,
        subs,
      }
  } else {
    return {
      [key]: question.id,
      homeworkScore: question.homeworkScore,
      homeworkOrder: index
    }
  }
}
// 拖拽排序
const dragging = ref(false)
const sortable = useTemplateRef('sortable')
// 分数变化时自动统计
watch(questions, () => {
  setTimeout(() => {
    useSortable(sortable, questions.value, {
      dragClass: 'dragging',
      handle: '.drag',
      filter: '.action',
      onStart: () => dragging.value = true,
      onEnd: () => dragging.value = false,
    })
  }, 700)

  // 自动合计每道题的分数，特别是填空题和材料题
  scores.value = questions.value.map((e,index) => calcScore(e, index))

  const statist = {}

  // 统计每种题型
  questions.value.forEach(({ type }, index) => {
    if (statist.hasOwnProperty(type)) {
      statist[type].total += 1
      statist[type].score += scores.value[index].homeworkScore
    } else {
      statist[type] = {
        total: 1,
        score: scores.value[index].homeworkScore
      }
    }
  })

  // 汇总所有题型
  statistics.value = {
    total: questions.value.length,
    scores: scores.value.reduce((total, e) => total + e.homeworkScore, 0),
    list: statist
  }
}, { deep: true })

// 选中状态
const focus = ref(null)
// 移动题目
const move = (index, moveDown = false) => {
  const targetIndex = moveDown ? index + 1 : index - 1
  const source = { ...questions.value[index] }

  questions.value[index] = questions.value[targetIndex]
  questions.value[targetIndex] = source

  focus.value = targetIndex
}
// 删除题目
const remove = (index) => {
  questions.value = questions.value.filter((_,_index) => index != _index)
}

// 自动排序
const autoSort = () => {
  useConfrimDialog({
    header: '自动排序',
    form: SortView,
    width: 350,
    onConfirm: (questionSorts) => {
      const list  = []
      questionSorts.forEach(e => {
        questions.value.forEach(question => {
          if (question.type == e.value) {
            list.push(question)
          }
        })
      })
      questions.value = list
    }
  })
}

// 保存作业
const saving = ref(false)
const save = async () => {
  saving.value = true

  const formData = {
    // categoryId: homework.value.categoryId,
    homeworkTitle: homework.value.homeworkTitle,
    homeworkContent: homework.value.homeworkContent,
    // totalScore: homework.value.totalScore,
    totalScore: scores.value.reduce((total, e) => total + e.homeworkScore, 0),
    questions: scores.value
  }

  const result = await api.update(homework.value.homeworkId, formData)
  MessagePlugin.success('保存成功')

  saving.value = false
}

// 右侧题目详情和作业设置
const cardPos = ref(0)
</script>

<template>
  <s-page v-if="homework?.homeworkId" :title="homework.homeworkTitle" nav-back class="page-homework">
    <!-- <template #header-extra>
      <t-button theme="primary" :loading="saving" :disabled="!homework.homeworkTitle" @click="save()">
        <template #icon><ph-floppy-disk class="t-icon" /></template>
        <span>保存作业</span>
      </t-button>
    </template> -->
    <!-- 快捷操作 -->
    <template #quick>
      <t-button theme="default" @click="addQuestion()">
        <template #icon><ph-hand-tap class="t-icon" /></template>
        <span>手动选题</span>
      </t-button>
      <t-button theme="default" @click="addQuestion(true)">
        <template #icon><ph-hand-waving class="t-icon" /></template>
        <span>系统抽题</span>
      </t-button>
      <t-button v-if="questions?.length > 3" theme="default" @click="autoSort">
        <template #icon><ph-shuffle class="t-icon" /></template>
        <span>自动排序</span>
      </t-button>
    </template>

    <template #aside-right>
      <s-page-sider borderless style="width: 320px">
        <template #title>
          <t-radio-group v-model="cardPos" variant="default-filled">
            <!-- <t-radio-button v-if="focus" value="normal">题目详情</t-radio-button> -->
            <t-radio-button :value="0">题目详情</t-radio-button>
            <t-radio-button :value="1">作业设置</t-radio-button>
          </t-radio-group>
        </template>

        <div v-if="cardPos == 0" class="statistics">
          <!-- <h4>分数统计</h4> -->
          <div>共 {{statistics.total}} 道，总计 {{statistics.scores}} 分</div>
          <div v-for="(question, type) in statistics.list" class="item">
            <h4>{{ types[type].label }}</h4>
            <div class="score">共 {{question.total}} 道，总计 {{question.score}} 分</div>
          </div>
        </div>
        <template v-else-if="cardPos == 1">
          <t-form-item label="作业名称" required-mark>
            <t-input v-model="homework.homeworkTitle" :maxcharacter="200" />
          </t-form-item>
          <t-form-item label="作业说明">
            <t-textarea v-model="homework.homeworkContent" autosize />
          </t-form-item>
        </template>
        <!-- <template #footer>
          <t-button theme="default" variant="base" @click="$router.back()">取消返回</t-button>
          <t-button theme="primary" :loading="saving" :disabled="!homework.homeworkTitle" @click="save()" style="flex: 2">保存作业</t-button>
        </template> -->
      </s-page-sider>
    </template>

    <!-- 题目列表 -->
    <div ref="sortable" class="page-homework-questions">
      <template v-for="(question,index) in questions">
        <question-view
          v-model="questions[index]"
          :index="index+1"
          :last="questions.length == index+1"
          :focus="focus == index"
          :drag="true"
          :dragging="dragging"
          @click="focus = focus == index ? null : index"
          @remove="remove(index)"
          @moveup="move(index)"
          @movedown="move(index, true)" />
      </template>
    </div>

    <template #footer>
      <div class="page-homework-bottom">
        <t-button theme="default" variant="base" @click="$router.back()">取消</t-button>
        <t-button theme="primary" :loading="saving" :disabled="!homework.homeworkTitle" @click="save()">保存作业</t-button>
      </div>
    </template>
  </s-page>
</template>

<style lang="less" scoped>
.page-homework {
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
  }

  .statistics {
    .item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 8px;
      padding: 8px 12px;
      border-radius: 6px;
      background: var(--td-gray-color-2);
      .score { color: var(--td-text-color-secondary) }
    }
  }
}
</style>
