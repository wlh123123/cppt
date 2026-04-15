import router from '@/router'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'

import useCourseResourceApi from '@/api/course/resource'

// 资源选择器
import ResourcePicker from './picker/index.vue'

// 字段映射
const fields = {
  id: 'resourceId',
  name: 'resourceName',
  type: 'fileType',
  // fileSize
}
/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useResource (courseId, categoryId, onSuccess) {
  const api = useCourseResourceApi(courseId, categoryId)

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
      })

      return { total, page, rows }
    })
  }

  /**
   * 添加资源
   * 
   * @return Promise
   */
  const add = (selectedIds) => {
    useConfrimDialog({
      header: '添加关联素材',
      form: ResourcePicker,
      formOptions: { selectedIds },
      width: 720,
      onConfirm: (resourceIds) => {
        return api.create({ resourceIds }).then(e => {
          e?.message && MessagePlugin.success(e?.message)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 保存资源更改
   * 
   * @return Promise
   */
  const save = (row) => {
    const data = {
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
   * @param object|array row 资源
   * @return Promise
   */
  const remove = (row) => {
    const { value, message, success } = useConfirmData(row, '关联素材', '删除')
    useConfrimDialog({
      header: '删除关联素材',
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

