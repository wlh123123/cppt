import router from '@/router'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'
import { MessagePlugin } from 'tdesign-vue-next'

// 数据接口
import useQuestionApi from '@/api/question'

// 移动到&复制到的分类选项
import SCategoryTree from '@/components/category/SCategoryTree.vue'
// 题目预览
import QuestionView from './components/question.vue'

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useQuestion(onSuccess) {
  // 接口实例
  const api = useQuestionApi()

  /**
   * 加载习题列表
   * 
   * @return Promise
   */
  const load = (params) => {
    return api.getList(params).then(e => e.data)
  }

  /**
   * 引用详情
   * 
   * @param int id 题目ID
   * @return Promise
   */
  const references = (id) => {
    return api.references(id)
  }

  /**
   * 创建题目
   */
  const create = (data) => {
    return api.create(data).then(e => {
      MessagePlugin.success(e?.message || success)
      return e
    })
  }

  /**
   * 更新更新
   */
  const update = (id, data) => {
    return api.update(id, data).then(e => {
      MessagePlugin.success(e?.message || success)
      onSuccess && onSuccess(e)
    })
  }

  /**
   * 删除习题，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const remove = (row) => {
    if (row?.referenceCount > 0) return MessagePlugin.warning('题目已被引用')

    const { value, message, success } = useConfirmData(row, '习题', '删除')
    useConfrimDialog({
      header: '删除习题',
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return api.remove(value).then(e => {
          MessagePlugin.success(e?.message || success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 移动到，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const move = (row) => {
    const { single, value, success } = useConfirmData(row, '习题', '移动', '移动')
    useConfrimDialog({
      header: '移动到',
      form: SCategoryTree,
      formOptions: { type: 'question' },
      onConfirm: (categoryId) => {
        return api.move(categoryId, value).then(e => {
          MessagePlugin.success(e?.message || success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 复制到，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const copy = (row) => {
    const { single, value, success } = useConfirmData(row, '习题', '复制', '复制')
    useConfrimDialog({
      header: '复制到',
      form: SCategoryTree,
      formOptions: { type: 'question' },
      onConfirm: (categoryId) => {
        return api.copy(categoryId, value).then(e => {
          MessagePlugin.success(e?.message || success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 习题预览
   * 
   * @param object row
   * @return Promise
   */
  const preview = (row) => {
    useConfrimDialog({
      header: '题目预览',
      form: QuestionView,
      formOptions: { data: row },
      width: 500,
      footer: false,
      closeOnOverlayClick: true
    })
  }

  /**
   * 编辑题目
   * 
   * @param object row
   */
  const edit = (row, replace = false) => {
    if (row) {
      const params = { id: row.id }
      const to = { name: 'UpdateQuestion', params }

      replace ? router.replace(to) : router.push(to)
    } else {
      router.push({ name: 'CreateQuestion' })
    }
  }

  /**
   * 创建题目
   */
  const add = (categoryId) => {
    router.push({ name: 'CreateQuestion', query: categoryId ? { categoryId } : null })
  }

  return {
    load, create, update, remove, move, copy
    , add, edit, preview
    , references
    , find: api.find
    , random: api.random
  }
}
