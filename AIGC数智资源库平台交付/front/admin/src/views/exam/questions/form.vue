<script setup>
import _ from 'lodash'
import router from '@/router'
import { useSortable } from '@vueuse/integrations/useSortable'
import { useVarsStore, useQuestionCategoryStore } from '@/store'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { answerColumns } from './constants'
import { types, complexity, QuestionTypes, QuestionComplexity } from './constants'
import { YesOrNo, hans, engs } from './constants'
import { MessagePlugin } from 'tdesign-vue-next'

// 数据接口
import useQuestionApi from './index'

// 题目选择器
import QuestionForm from './index.vue'

// 数据接口
const api = useQuestionApi()

// 填空题答案 {text: '文本', rate: `得分比例`}
const answer = { text: '', rate: 100 }

// 判断题的选项或问答题的答案标准
// {text: '文本', value: '问答题的分数或判断题的对错，新增用数字0分别代表：问答题的0分，判断题的非选状态'}
const option = {
  // 问答题和选择题
  text: '',
  // 选择题
  correct: false,
  // 问答题和填空题
  score: 0,
  // 填空题
  mode: 0,
  answers: [], // {...answer} 
}

// 选项最多数量
const maxOptions = 10

// 默认数据配置
const defaultData = {
  // 题型
  type: QuestionTypes[0].value,
  // 难度
  difficulty: QuestionComplexity[QuestionComplexity.length-1].value,

  content: '', // 题目
  answer: '', // 问答题的参考答案
  score: 0, // 总分
  analysis: '', // 解析

  // 判断题
  correct: 1, //是否正确

  // 问答题/选择题/填空题
  options: [{ ...option, correct: true, key: 0 }], //选项1

  // 多选题
  missed: 0, // 多选题漏选是否得分
  missedRate: 0,// 漏选得分比例

  // 填空题特有
  caseInsensitive: true, //不区分大小写
  ignoreSymbol: true, //忽略符号
  ignoreAnswerOrder: true, //答案顺序不作要求

  // 材料题特有的关联题目
  questions: [],// 提交使用id数组，返回应该是 {id:题目ID, subject:题目}
}

// 表格数据
const data = ref(_.cloneDeep(defaultData))

// 题型：可以用Q.choice来判断题型
const Q = computed(() => ({[data.value.type]: true}))
// 是否被引用
const isReference = computed(() => data.value?.referenceCount > 0)

// 习题分类
const categories = ref()

// 初始化数据
onMounted(() => {
  // 加载习题分组
  useQuestionCategoryStore().load().then(e => {
    categories.value = e
  })

  // 路由判断，不传id是新增
  const route = useRoute()
  const { categoryId } = route.query
  const { id } = route.params

  // 表单默认数据
  data.value = _.cloneDeep(defaultData)

  if (id) {
    // 编辑习题
    data.value.id = id
    api.find(id).then(e => {
      Object.assign(data.value, e)
      data.value.options = e.options
    })
    form.value.reset()
  } else if (categoryId) {
    // 在分类下创建习题
    data.value.categoryId = +categoryId
  }
})

// 表单验证规则
const rules = computed(() => {
  return {
    categoryId: [{ required: true, message: '请选择习题分组' }],
    type: [{ required: true, message: '请选择题目类型' }],
    difficulty: [{ required: true, message: '请选择难度等级' }],
    content: [{ required: true, message: '请填写题目详情' }],
    score: [{ required: true, message: '请填写总分' }],
    questions: [{ 
      validator: () => data.value.type != 'material' || data.value.questions?.length > 0,
      message: '材料题至少需要添加一道题'
    }],
    questions: [{ 
      validator: () => data.value.type != 'material' || data.value.questions?.length > 0,
      message: '材料题至少需要添加一道题'
    }],
  }
})

// 判断题的选项或问答题的答案标准
const addOption = () => {
  if (isOptionsCanAdd.value) {
    data.value.options.push({ ...option, key: data.value.options.length })
  }
}
// 删除选项
const delOption = (index) => {
  const { options } = data.value
  if (options.length > 1) {
    data.value.options = options.filter((_,i) => i != index)
  }
}
// 是否能增加选项
const isOptionsCanAdd = computed(() => data.value.options?.length < maxOptions)

// 单选选中
const checkChoice = (optionIndex) => {
  data.value.options.forEach((e, index) => {
    e.correct = optionIndex == index
  })
}

// 添加填空题答案
const addAnswer = (text, index) => {
  const answers = data.value.options[index].answers
  answers.push({ text: text.pop(), rate: 0, mode: 0 })
  answers.forEach((e,index) => e.index = index+1)
}

// 材料题
const addQuestion = () => {
  useConfrimDialog({
    header: '选择关联题目',
    form: QuestionForm,
    formOptions: { popup: true },
    width: 720,
    onConfirm: (questions) => {
      const exsits = data.value.questions.map(e => e.id)
      questions.forEach(e => {
        if (!exsits.includes(e.id) && e.id != data.value.id) {
          data.value.questions.push(e)
        }
      })
      // data.value.questions = [ ...data.value.questions ]
    }
  })
}
// 删除关联题目
const delQuestion = (index) => {
  data.value.questions = data.value.questions.filter((_,i) => i != index)
}

// 拖拽排序
const sortable = ref(null)
watch(sortable, () => {
  if (sortable.value) {
    const dragOptions = { handle: '.dragger', dragClass: 'draggerContent' }

    if (Q.value?.fill || Q.value?.essay || Q.value?.single_choice || Q.value?.multiple_choice) {
      useSortable(sortable, data.value.options, dragOptions)
    } else if (Q.value?.material) {
      useSortable(sortable, data.value.questions, dragOptions)
    }
  }
}, { immediate: true })

// 保存后创建下一题
const autoNext = ref(true)

// 保存
const saving = ref(false)
const form = useTemplateRef('form')
const save = async () => {
  if (true === await form.value.validate()) {
    saving.value = true

    const question = toValue(data)
    if (question.id) {
      // 更新保存
      await api.update(question.id, question).then(() => router.back())
    } else {
      // 新建保存
      await api.create(question).then(e => {
        if (autoNext.value) {
          // 自动创建下一条，重置数据
          data.value = Object.assign(_.cloneDeep(defaultData), {
            type: question.type,
            categoryId: question.categoryId,
            difficulty: question.difficulty, //QuestionComplexity[QuestionComplexity.length-1].value,
          })

          // 表单不要出现检验结果
          // form.value.reset()
        } else {
          router.back()
        }
      }).catch(e => {
        e?.data?.message && MessagePlugin.error(e.data.message)
      })
    }

    saving.value = false
  }
}
</script>

<template>
  <s-page :title="data.id ? `编辑题目` : '新建题目'" nav-back class="page-question">
    <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
      <h4>题目设置</h4>
      <template v-if="!data.id">
        <t-form-item label="习题分组" name="categoryId">
          <t-cascader
            v-model="data.categoryId"
            :options="categories"
            :keys="{ label: 'name', value: 'id', children: 'child' }"
            check-strictly
            clearable />
        </t-form-item>
        <t-form-item label="类型" name="type">
          <t-select v-model="data.type" :options="QuestionTypes" clearable />
        </t-form-item>
      </template>
      <t-form-item label="难度等级" name="difficulty">
        <t-radio-group v-model="data.difficulty" :options="QuestionComplexity" />
      </t-form-item>
      <t-form-item :label="Q.material?'材料':'题目'" name="content">
        <s-editor v-model="data.content" />
      </t-form-item>

      <!-- 材料题关联题目 -->
      <t-form-item v-if="Q.material" name="questions" label-align="top">
        <template #label>
          <h4>题目</h4>
        </template>
        <div style="width: 100%">

          <s-text v-if="isReference" theme="warning">已被引用不允许添加或删除题目</s-text>
          <t-button v-else theme="primary" size="small" :disabled="isReference" @click="addQuestion">
            <span>添加题目</span>
            <template #icon><ph-plus /></template>
          </t-button>

          <div ref="sortable">
            <div v-for="(question,index) in data.questions" :key="question.id" class="question">
              <div class="question-header dragger">
                <t-space :size="4" align="center">
                  <span>{{ 1 + index}}.</span>
                  <span>{{ types[question.type].label }}</span>
                  <span>（{{ question.score }}分）</span>
                </t-space>
                <s-button v-if="!isReference && data.questions.length > 1" icon-tip="删除" icon="ph-trash-simple" size="small" @click="delQuestion(index)"></s-button>
              </div>
              <div v-html="question.content || question.name"></div>
            </div>
          </div>
        </div>
      </t-form-item>
      
      <!-- 如果是材料题下面不用看 -->
      <template v-else>
        <template v-if="Q.essay || Q.fill || Q.single_choice || Q.multiple_choice">
          <h4 v-if="Q.single_choice || Q.multiple_choice">选项设置</h4>
          <div id="choice" :class="{answers: Q.fill}"></div>
        </template>

        <h4>答案设置</h4>
        <!-- 是否判断题 -->
        <template v-if="Q.judge">
          <t-form-item label="参考答案" name="correct" required-mark>
            <t-radio-group v-model="data.correct" :options="YesOrNo" />
          </t-form-item>
        </template>
        <!-- 问答题 -->
        <template v-else-if="Q.essay">
          <t-form-item label="参考答案" name="answer">
            <s-editor v-model="data.answer" />
          </t-form-item>
        </template>
        <!-- 填空题 -->
        <template v-else-if="Q.fill">
          <t-space size="small" direction="vertical" style="padding:12px 0">
            <t-checkbox v-model="data.caseInsensitive">填空答案不区分大小写</t-checkbox>
            <t-checkbox v-model="data.ignoreSymbol">填空题答案忽略符号</t-checkbox>
            <!-- <t-checkbox v-model="data.ignoreAnswerOrder">对答案顺序不作要求【什么意思】</t-checkbox> -->
          </t-space>
        </template>

        <!-- 所有都有 -->
        <t-form-item label="解析" name="analysis">
          <s-editor v-model="data.analysis" />
        </t-form-item>

        <h4>评分标准设置</h4>
        <!-- 填空题 -->
        <div v-if="Q.fill" class="answers">
          <template v-for="(option, index) in data.options">
            <h5>第{{hans[index]}}空</h5>
            <t-form-item label="分数" required-mark>
              <t-input-number v-model="option.score" :min="0" :max="100" :allow-input-over-limit="false" theme="normal" />
            </t-form-item>
            <t-form-item label="评分标准">
              <t-radio-group v-model="option.mode">
                <t-radio :value="0">与参考答案完全匹配时才得分</t-radio>
                <t-radio :value="1">按照填写内容酌情给分</t-radio>
              </t-radio-group>
            </t-form-item>
            <s-table
              v-if="option.mode == 1"
              rowKey="index"
              :data="option.answers"
              :columns="answerColumns"
            >
              <template #rate="{ row }">
                <t-input-number v-model="row.rate" :min="0" :max="option.score" :allow-input-over-limit="false" theme="normal" size="small" align="center" auto-width />
              </template>
            </s-table>
          </template>
        </div>
        <!-- 其它需要总分 -->
        <t-form-item v-else label="总分" name="score" required-mark>
          <t-input-number v-model="data.score" :min="0" :max="100" :allow-input-over-limit="false" theme="normal" />
        </t-form-item>
        <div id="essay"></div>
        <!-- 多选题评分 -->
        <t-form-item v-if="Q.multiple_choice" label="评分标准" name="missed">
          <t-radio-group v-model="data.missed">
            <t-radio :value="0">漏选不得分</t-radio>
            <t-radio :value="1">
              <t-space :size="8" size="small">
                <span>漏选得</span>
                <t-input-number v-model="data.missedRate" :min="0" :max="data.score" :allow-input-over-limit="false" theme="normal" size="small" align="center" auto-width />
                <span class="score-gray">的分数</span>
              </t-space>
            </t-radio>
          </t-radio-group>
        </t-form-item>
      </template>
    </t-form>

    <Teleport
      v-if="Q.essay || Q.fill || Q.single_choice || Q.multiple_choice"
      :to="Q.essay ? '#essay' :'#choice'"
      defer
    >
      <div>
        <s-text v-if="isReference && Q.fill" theme="warning">已被引用不允许添加或删除填空</s-text>
        <t-button
          v-else-if="isOptionsCanAdd"
          theme="primary"
          size="small"
          @click="addOption">
          <template #icon><ph-plus /></template>
          <span>新增{{Q.essay ? '标准' : (Q.fill ? '填空' : '选项')}}</span>
        </t-button>
      </div>

      <div ref="sortable">
        <div v-for="(option, index) in data.options" :key="option.key" class="options">
          <div class="options-header dragger">
            <span>{{ Q.essay ? `标准${hans[index]}`: (Q.fill ? `第${hans[index]}空` : `选项${engs[index]}`) }}</span>
            <s-button v-if="!isReference && data.options.length > 1" icon-tip="删除" icon="ph-trash-simple" size="small" @click="delOption(index)"></s-button>
          </div>
          <div v-if="Q.fill">
            <t-tag-input v-model="option.answers" :readonly="isReference" excess-tags-display-type="break-line" placeholder="请输入并回车，支持创建多个答案" @enter="e => addAnswer(e, index)">
              <template #tag="{value}">{{ value.text }}</template>
            </t-tag-input>
          </div>
          <template v-else>
            <!-- 选项内容 -->
            <s-editor v-model="option.text" />
            <!-- 问答题 -->
            <div v-if="Q.essay" class="option-score">
              <t-space :size="4" align="center">
                <span>分值设置</span>
                <t-input-number v-model="option.score" :min="0" theme="normal" size="small" align="center" auto-width />
                <span class="score-gray">分</span>
              </t-space>
            </div>
            <!-- 单选题 -->
            <t-radio v-else-if="Q.single_choice" name="option" v-model="option.correct" @click="checkChoice(index)">设为正确答案</t-radio>
            <!-- 多选题 -->
            <t-checkbox v-else name="option" v-model="option.correct">设为正确答案</t-checkbox>
          </template>
        </div>
      </div>
    </Teleport>

    <template #bottom>
      <div class="page-question-bottom">
        <t-checkbox v-if="!data.id" v-model="autoNext">继续创建下一题</t-checkbox>
        <t-button theme="default" variant="base" @click="$router.back()">取消</t-button>
        <t-button theme="primary" :loading="saving" @click="save()">{{ data.id ? `保存更新` : (autoNext ? '立即创建' : '确定') }}</t-button>
      </div>
    </template>
  </s-page>
</template>

<style lang="less" scoped>
.page-question {
  h4 {
    margin-top: 24px;
    padding-bottom: 8px;
  }

  .t-form {
    width: 80%;
    max-width: 1200px;
    margin: 0 auto;
    padding-bottom: 20px;
    .footer {
      display: flex;
      align-items: center;
      // justify-content: center;
      gap: 10px;
      margin-top: 20px;
    }
  }

  :deep(.t-form__label.t-form__label--required.t-form__label--top label) {
    display: flex;
    align-items: center;
  }
  :deep(.t-form__label.t-form__label--top) {
    padding-right: 0 !important;
  }
  .t-form__item {
    margin-bottom: 8px !important;
    :deep(.t-input__extra) { position: initial;}
  }
  // 填空题答案
  .answers {
    padding: 12px 16px;
    border-radius: 4px;
    background: var(--td-gray-color-1);
    display: flex;
    flex-direction: column;
    gap: 8px;
    .answer {
      border-radius: 8px;
      padding: 12px;
      background: #FFFFFF;
      border: 1px solid var(--td-gray-color-3);
    }
  }
  .options {
    display: flex;
    flex-direction: column;
    gap: 6px;
    margin-top: 8px;
    &-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: 500;
    }
    // 问答题/选择题的选项
    .option-score {
      padding: 4px 8px;
      border-radius: 6px;
      color: var(--td-text-color-primary);
      background: var(--td-brand-color-1);

      // 分值设置灰色文字
      .score-gray { color: var(--td-gray-color-5) }
    }
  }

  .question {
    display: flex;
    flex-direction: column;
    gap: 8px;
    padding: 8px 16px;
    margin-top: 12px;
    border-radius: 8px;
    border: 1px solid var(--td-gray-color-3);

    &-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: 500;
    }
  }

  .question, .options {
    background: initial;
    .dragger {
      cursor: move;
    }
  }
  .draggerContent {
    padding: 4px 8px;
    border-radius: 6px;
    color: var(--td-text-color-primary);
    background: var(--td-brand-color-1);
  }

  &-bottom {
    display: flex;
    justify-content: center;
    padding: 20px;
    gap: 12px;
    z-index: 1;
    // border-top: ;
    box-shadow: 0px -1px 2px 0px #17171708;
    box-shadow: 0px -1px 3px 0px #1717170D;
  }

  h4 {
    display: flex;
    gap: 8px;

    &:before {
      content: '';
      width: 3px;
      margin: 6px 0;
      border-radius: 100px;
      overflow: hidden;
      background: var(--td-brand-color-7);
    }
  }
}
</style>