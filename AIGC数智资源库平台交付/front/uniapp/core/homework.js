import http from './http'

export default function useHomeworkApi(homeworkId, courseId, catalogId) {
  const url = `/course/front/homeworks/${homeworkId}/submissions`
  /**
   * 获取作业详情
   * 
   * return Promise
   */
  const get = () => {
    return http.post(url, {
      courseId,
      catalogId,
      isFinalSubmit: false
    }).then(e => {
      if (e.code != 0 && e.code != 200) {
        throw e
      }
      const { submissionId, homeworkStructure: homework } = e.data
      homework.submissionId = submissionId
      homework.questions = formatQuestions(homework.questions || [])
      return homework
    })
  }

  /**
   * 提交作业
   * 
   * return Promise
   */
  const submit = (submissionId, questions) => {
    const answers = {}
    questions.forEach(question => {
      const { id } = question
      const pid = question?.extra?.id

      if (pid) {
        // @doggy
        const answer = formatData(question, 'subId', 'blankSubs')
        const doggy = answer.answer?.fillData ?? answer.answer
        if (answers.hasOwnProperty(pid)) {
          answers[pid].answer.subs.push({ subId: id,  ...doggy })
        } else {
          answers[pid] = {
            questionId: pid,
            answer: { subs: [{ subId: id, ...doggy }] }
          }
        }
      } else {
        answers[id] = formatData(question)
      }
    })

    return http.post(url, {
      courseId,
      catalogId,
      submissionId,
      isFinalSubmit: true,
      answers: Object.values(answers)
    })
  }

  return { get, submit }
}

// 格式化列表
const formatQuestions = (items, extra = null) => {
  return items?.map(e => format(e, extra))?.flat()
}

// 格式化返回的数据
const format = (data, extra = null) => {
  const question = {
    id: data.questionId,
    type: data.questionType,
    title: data.questionTitle,
    content: data.questionContent,
    score: data?.homeworkScore || 0,
    answer: null,
    extra, // 材料题扩展属性
  }

  // 材料题关联题目
  if (question.type == 'material') {
    return formatQuestions(data?.materialData?.subQuestions || [], question)
  }
  // 选择题
  else if (question.type == 'single_choice' || question.type == 'multiple_choice') {
    question.options = data?.choiceData?.options?.map((e,oIndex) => ({
      key: e.optionKey,
      text: e.optionContent,
    }))
    if (question.type == 'multiple_choice') {
      question.answer = []
    }
  }
  // 填空题
  else if (question.type == 'fill') {
    question.options = data?.fillData?.fillBlanks?.map((e,oIndex) => ({
      key: oIndex,
      id: e.blankId,
      score: e?.homeworkScore || 0,
      answer: null
    }))
  }

  return question
}

// 格式化需要提交的数据
const formatData = (data, blankId = 'blankId', fillBlanks = 'fillBlanks') => {
  const formData = { questionId: data.id }

  // 问答题
  if (data.type == 'essay') {
    const value = data.answer || ''
    formData.answer = { essayData: { value } }
  }
  // 单选题
  else if (data.type == 'single_choice') {
    const options = data.options?.map((e) => ({
      optionKey: e.key,
      value: e.key === data.answer
    }))
    formData.answer = { choiceData: { options } }
  }
  // 多选题
  else if (data.type == 'multiple_choice') {
    const options = data.options?.map((e) => ({
      optionKey: e.key,
      value: Boolean(data.hasAnswer && data.answer.includes(e.key))
    }))
    formData.answer = { choiceData: { options } }
  }
  // 判断题对错
  else if (data.type == 'judge') {
    const value = Boolean(data.answer)
    formData.answer = { trueFalseData: { value } }
  }
  // 填空题
  else if (data.type == 'fill') {
    const options = data.options?.map((e, index) => ({
      [blankId]: e.id,
      value: e.answer || ''
    }))
    formData.answer = { fillData: { [fillBlanks]: options } }
  }

  return formData
}
