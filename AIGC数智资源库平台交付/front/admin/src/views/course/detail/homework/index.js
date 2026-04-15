import router from '@/router'
import { transform, reverseTransform } from '@/utils/transformer'

import useCourseHomeworkApi from '@/api/course/review'

// 字段映射
const fields = {
  id: 'homeworkId',
  name: 'homeworkTitle',
}

// 字段映射
const studentFields = {
  id: 'studentId',
  name: 'studentName',
}

/**
 * 
 * @return object
 */
export default function useHomework(courseId, categoryId, homeworkId) {
  const api = useCourseHomeworkApi(courseId)

  /**
   * 加载作业列表
   * 
   * @return Promise
   */
  api.load = (params) => {
    return api.getList(params).then(e => {
      let { total, page, items: rows } = e?.data
      rows = transform(rows || [], fields)
      return { total, page, rows }
    })
  }

  /**
   * 加载作业列表
   * 
   * @return Promise
   */
  api.loadReviews = (params) => {
    params.catalogId = categoryId
    return api.reviews(homeworkId, params).then(e => {
      let { total, page, items: rows } = e?.data
      rows = transform(rows || [], studentFields)
      return { total, page, rows }
    })
  }

  // @doggy 格式化老师批阅
  const formatReview = (question) => {
    if (question?.blankSubs !== null) {
      return Object.fromEntries(question.blankSubs?.map(e => [e.subId, e?.reviewScore ?? null]))
    } else if (question?.subs !== null) {
      return api.formatReviews(question?.subs)
    }
    return question?.reviewScore ?? null
  }
  api.formatReviews = (questions) => {
    return Object.fromEntries(
      questions?.map(question => {
        return [question.questionId, formatReview(question)]
      }).filter(e => e[1] !== null)
    )
  }

  // @doggy 格式化学生答案
  const formatAnswer = (answer) => {
    if (answer?.essayData !== null) {
      return answer.essayData?.value || ''
    } else if (answer?.choiceData !== null) {
      return Object.fromEntries(answer.choiceData?.options?.map(e => [e.optionKey, e.value]))
    } else if (answer?.trueFalseData !== null) {
      return Boolean(answer.trueFalseData?.value)
    } else if (answer?.fillData !== null) {
      return Object.fromEntries(answer.fillData?.fillBlanks?.map(e => [e.blankId, e.value]))
    }  else if (answer?.blankSubs !== null) {
      return Object.fromEntries(answer.blankSubs?.map(e => [e.subId, e.value]))
    } else if (answer?.subs !== null) {
      return api.formatAnswers(answer?.subs, 'subId')
    }
    return null
  }
  api.formatAnswers = (questions, questionId = 'questionId') => {
    return Object.fromEntries(
      questions?.map(question => {
        return [question[questionId], formatAnswer(question?.answer || question)]
      }).filter(e => e[1] !== null)
    )
  }

  // 返回可操作方法
  return api
}

