import http from '../http'
import useStandardApi from '../standard'
import useQuestionApi from '../question'

/**
 * 作业管理
 * 
 * @return Object
 */
export default function useHomeworkApi() {
  const url = `/evaluate/homeworks`
  const api = useStandardApi(url, 'homeworkIds')

  /**
   * 查询作业详情
   */
  const find = (id) => {
    return api.find(id).then(e => {
      e.data.questions = useQuestionApi().formatQuestions(e.data?.questions || [])
      return e.data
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
      homeworkIds: Array.isArray(id) ? id : [id],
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
   * 引用情况
   * 
   * @return Promise
   */
  const references = (id) => {
    return http.get(`${url}/${id}/references`).then(e => e?.data || [])
  }

  return { ...api, find, copy, move, references }
}
