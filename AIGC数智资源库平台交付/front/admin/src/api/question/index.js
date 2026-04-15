import http from '../http'
import { transform, reverseTransform } from '@/utils/transformer'
import useStandardApi from '../standard'

/**
 * 题目管理
 * 
 * @return Object
 */
export default function useQuestionApi() {
  const url = `/evaluate/questions`
  const api = useStandardApi(url, 'questionIds')

  // 字段映射
  const fields = {
    id: 'questionId',
    type: 'questionType',
    name: 'questionTitle',
    content: 'questionContent',
    score: 'totalScore',
    analysis: 'analysisContent',
  }

  // @doggy 格式化返回的数据
  const format = (data) => {
    // 判断题对错
    data.correct = data?.trueFalseData?.isCorrect ? 1 : 0
    data.homeworkScore = data?.homeworkScore ?? data.score

    // 材料题关联题目
    if (data.type == 'material') {
      data.questions = formatQuestions(data?.materialData?.subQuestions || [])
    }
    // 问答题
    else if (data.type == 'essay') {
      const { gradingStandards = [], referenceAnswer = '' } = data?.essayData || {}
      data.options = gradingStandards?.map((e,oIndex) => ({
        key: oIndex,
        text: e?.standardContent,
        score: e?.standardScore || 0
      }))
      // 参考答案
      data.answer = referenceAnswer
    }
    // 选择题
    else if (data.type == 'single_choice' || data.type == 'multiple_choice') {
      const { options = [], choiceScoring = {} } = data?.choiceData || {}
      data.options = options?.map((e,oIndex) => ({
        key: oIndex,
        text: e.optionContent,
        correct: Boolean(e?.isCorrect)
      }))
      // 多选题漏选评分标准
      data.missed = choiceScoring?.scoringMode
      data.missedRate = choiceScoring?.partialCreditPercentage || 0
    }
    // 填空题
    else if (data.type == 'fill') {
      const { fillBlanks = [], fillSettings = {} } = data?.fillData || {}
      data.options = fillBlanks?.map((e,oIndex) => ({
        key: oIndex,
        id: e.blankId,
        score: e.blankScore,
        homeworkScore: e?.homeworkScore ?? e.blankScore,
        mode: e.scoringMode,
        answers: e?.answers?.map((a,aIndex) => ({
          index: aIndex + 1,
          text: a?.referenceAnswer || null,
          rate: e.scoringMode == 1 ? (a?.creditPercentage || 100) : 100
        })).filter(a => a.text)
      }))
      // 填空题评分设置
      data.caseInsensitive = Boolean(fillSettings?.caseInsensitive)
      data.ignoreSymbol = Boolean(fillSettings?.ignoreSymbol)
      data.ignoreAnswerOrder = Boolean(fillSettings?.ignoreAnswerOrder)
    }

    return data
  }

  // 格式化需要提交的数据
  const formatData = (data) => {
    const formData = {
      categoryId: data.categoryId,
      questionType: data.type,
      difficulty: data.difficulty,
      questionTitle: data.content.replace(/<[^>]*>/g, ''),
      questionContent: data.content,
      totalScore: data.score,
      analysisContent: data.analysis,
    }
    // 材料题
    if (data.type == 'material') {
      formData.materialData = {
        subQuestionIds: data.questions?.map(e => e.id)
      }
      // 总分
      formData.totalScore = data.questions?.reduce((total, e) => {
        return total + e.score
      }, 0)
    }
    // 问答题
    else if (data.type == 'essay') {
      formData.essayData = {
        referenceAnswer: data.answer,
        gradingStandards: data.options?.map((e,index) => ({
          standardContent: e.text,
          standardScore: e.score,
          sortOrder: index
        }))
      }
    }
    // 选择题
    else if (data.type == 'single_choice' || data.type == 'multiple_choice') {
      formData.choiceData = {
        options: data.options?.map((e,index) => ({
          optionKey: index,
          optionContent: e.text,
          isCorrect: Boolean(e.correct),
          sortOrder: index
        }))
      }
      if (data.type == 'multiple_choice') {
        formData.choiceData.choiceScoring = {
          scoringMode: data.missed ? 1 : 0,
          partialCreditPercentage: 0 + data.missedRate,
        }
      }
    }
    // 判断题对错
    else if (data.type == 'judge') {
      formData.trueFalseData = {
        isCorrect: Boolean(data.correct)
      }
    }
    // 填空题
    else if (data.type == 'fill') {
      formData.fillData = {
        fillBlanks: data.options?.map((e, index) => ({
          blankName: index,
          blankScore: e.score,
          scoringMode: e.mode,
          sortOrder: index,
          answers: e.answers.map((a,aindex) => ({
            referenceAnswer: a.text,
            creditPercentage: e.mode == 1 ? a.rate : 100,
            sortOrder: aindex
          }))
        })),
        fillSettings: {
          caseInsensitive: data.caseInsensitive,
          ignoreSymbol: data.ignoreSymbol,
          ignoreAnswerOrder: data.ignoreAnswerOrder,
        }
      }
      // 总分
      formData.totalScore = data.options?.reduce((total, e) => total + e.score, 0)
    }

    return formData
  }

  // 格式化列表
  const formatQuestions = items => {
    return transform(Array.isArray(items) ? items : [], fields)?.map(format)
  }

  // 获取列表
  const getList = (params) => {
    return api.getList(params).then(e => {
      e.data.items = formatQuestions(e?.data?.items || [])
      return e
    })
  }

  // 创建
  const create = (data) =>  {
    return api.create(formatData(data))
  }

  // 更新
  const update = (id, data) => {
    return api.update(id, formatData(data))
  }

  // 查询
  const find = (id) => {
    return api.find(id).then(e => {
      const data = transform([e.data], fields)[0]
      return format(data)
    })
  }

  /**
   * 复制到
   * 
   * @param int targetCategoryId 目标分组ID
   * @param int|array id
   * @param string action move|copy
   * @return Promise
   */
  const copy = (targetCategoryId, id, action = 'copy') => {
    const data = {
      targetCategoryId,
      questionIds: Array.isArray(id) ? id : [id],
      action
    }
    return http.post(`${url}/copy`, data)
  }

  /**
   * 移动到
   * 
   * @param int targetCategoryId 目标分组ID
   * @param int|array id
   * @return Promise
   */
  const move = (targetCategoryId, id) => copy(targetCategoryId, id, 'move')

  /**
   * 随机抽题
   * 
   * @return Promise
   */
  const random = (data, prepare = false) => {
    if (prepare) {
      return http.post(`${url}/statistics`, data).then(e => e?.data?.statistics || [])
    } else {
      return http.post(`${url}/random`, data).then(e => formatQuestions(e?.data || []))
    }
  }

  /**
   * 引用情况
   * 
   * @return Promise
   */
  const references = (id) => {
    return http.get(`${url}/${id}/references`).then(e => e?.data || [])
  }

  return { ...api, getList, find, create, update, copy, move, random, references, formatQuestions }
}
