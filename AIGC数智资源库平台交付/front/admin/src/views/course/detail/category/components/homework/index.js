import router from '@/router'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'

import useCourseHomeworkApi from '@/api/course/homework'

// 作业选择器
// import HomeworkPicker from './picker/index.vue'
import HomeworkPicker from '@/views/exam/homework/index.vue'

// 字段映射
const fields = {
  id: 'homeworkId',
  name: 'homeworkTitle',
}

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useHomework (courseId, categoryId, onSuccess) {
  const api = useCourseHomeworkApi(courseId, categoryId)

  /**
   * 加载列表
   * 
   * @return Promise
   */
  const load = (params = {}) => {
    return api.getList(params).then(e => {
      let { total, page, items: rows } = e?.data
      rows = transform(rows || [], fields)

      rows.forEach(e => {
        e.changed = false
        // 多选不能是空，这里处理
        e.knowledgePoint = e.knowledgePoint || []
        // 只需要分组ID
        e.groupIds = e.groups?.map(e => e.id)
        if (!e.groupIds?.length) {
          e.groupIds = [-1]
        }
      })

      return { total, page, rows }
    })
  }

  /**
   * 添加作业
   * 
   * @return Promise
   */
  const add = (selectedIds) => {
    useConfrimDialog({
      header: '添加关联作业',
      form: HomeworkPicker,
      // formOptions: { courseId, categoryId },
      formOptions: { popup: true, selectedIds  },
      width: 720,
      onConfirm: (homeworks) => {
        const homeworkIds = homeworks.map(e => e.id)
        return api.create({ homeworkIds }).then(e => {
          e?.message && MessagePlugin.success(e?.message)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 保存作业更改
   * 
   * @return Promise
   */
  const save = (row) => {
    const data = {
      groupIds: row.groupIds,
      isRequired: row.isRequired,
      knowledgePoint: row.knowledgePoint
    }

    return api.update(row.id, data).then(e => {
      // e?.message && MessagePlugin.success(e?.message)
      // onSuccess && onSuccess(e)
      row.changed = false
    })
  }

  /**
   * 删除，支持批量
   * 
   * @param object|array row 作业
   * @return Promise
   */
  const remove = (row) => {
    const { value, message, success } = useConfirmData(row, '关联作业', '删除')
    useConfrimDialog({
      header: '删除关联作业',
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return api.remove(value).then(e => {
          e?.message && MessagePlugin.success(e?.message)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  // 返回可操作方法
  return { load, add, save, remove, sort: api.sort }
}

