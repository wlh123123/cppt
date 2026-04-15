import router from '@/router'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'

// 数据接口
import useHomeworkApi from '@/api/homework'

// 创建作业表单
import Form from './components/form.vue'

// 移动到&复制到的分类选项
import SCategoryTree from '@/components/category/SCategoryTree.vue'

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useHomework(onSuccess) {
  // 字段映射
  const fields = {
    id: 'homeworkId',
    name: 'homeworkTitle',
  }

  // 接口实例
  const api = useHomeworkApi()

  /**
   * 获取列表
   * 
   * @param object params
   * @return Promise
   */
  const load = (params, selectedIds) => {
    return api.getList(params).then(e => {
      e.data.items = transform(e?.data?.items || [], fields).map((e) => Object.assign(e, { selected: selectedIds?.includes(e.id) }))
      return e.data
    })
  }

  /**
   * 引用详情
   * 
   * @param int id 作业ID
   * @return Promise
   */
  const references = (id) => {
    return api.references(id)
  }

  /**
   * 创建
   * 
   * @param object data
   * @return Promise
   */
  const create = (categoryId) => {
    categoryId = categoryId ?? null
    return useConfrimDialog({
      header: '新建作业',
      form: Form,
      formOptions: { categoryId },
      onConfirm: (data) => {
        return api.create(data).then(e => {
          edit(e.data)
        })
      }
    })
  }

  // /**
  //  * 编辑
  //  * 
  //  * @param object data
  //  * @return Promise
  //  */
  // const edit = (data) => {
  //   return useConfrimDialog({
  //     header: '编辑作业',
  //     form: Form,
  //     formOptions: { data },
  //     onConfirm: (data) => {
  //       return api.create(data).then(e => {
  //         edit(e.data)
  //       })
  //     }
  //   })
  // }

  /**
   * 去编辑
   * 
   * @param object row 作业
   */
  const edit = (row) => {
    const params = { id: row.id }
    router.push({ name: 'UpdateHomework', params })
  }

  /**
   * 更新
   * 
   * @param int id
   * @param object data
   * @return Promise
   */
  const update = (id, data) => {
    return api.update(id, data).then(e => {
      onSuccess(e)
      return e
    })
  }

  /**
   * 移动到，支持批量
   * 
   * @param object|array row 作业
   * @return Promise
   */
  const move = (row) => {
    const { single, value, success } = useConfirmData(row, '作业', '移动', '移动')
    useConfrimDialog({
      header: '移动到',
      form: SCategoryTree,
      formOptions: { type: 'homework' },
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
   * @param object|array row 作业
   * @return Promise
   */
  const copy = (row) => {
    const { single, value, success } = useConfirmData(row, '作业', '复制', '复制')
    useConfrimDialog({
      header: '复制到',
      form: SCategoryTree,
      formOptions: { type: 'homework' },
      onConfirm: (categoryId) => {
        return api.copy(categoryId, value).then(e => {
          MessagePlugin.success(e?.message || success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 删除，支持批量
   * 
   * @param object|array row 作业
   * @return Promise
   */
  const remove = (row) => {
    if (row?.referenceCount > 0) return MessagePlugin.warning('作业已被引用')

    const { value, message, success } = useConfirmData(row, '作业', '删除')
    useConfrimDialog({
      header: '删除作业',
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
   * 预览
   * 
   * @param object row 作业
   * @return Promise
   */
  const preview = (row) => {
    const params = { id: row.id }
    router.push({ name: 'PreviewHomework', params })
  }

  return {
    load, create, update, remove , move, copy
    , edit, preview
    , references
    , find: api.find
  }
}
