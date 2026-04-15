import router from '@/router'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'
import { MessagePlugin } from 'tdesign-vue-next'

// 数据接口
import useCourseApi from '@/api/course'

import SCategoryTree from '@/components/category/SCategoryTree.vue'
import VersionForm from './components/version.vue'

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useCourse(channel, onSuccess) {
  // 课程接口
  const api = useCourseApi()

  // 字段映射
  const fields = {
    id: 'courseId',
    name: 'courseName',
  }

  /**
   * 加载列表
   * 
   * @param object params 过滤筛选查询等
   * @return Promise
   */
  const load = (params) => {
    channel?.type && (params.courseType = channel.type)

    return api.getList(params).then(e => {
      e.data.items = transform(e?.data?.items || [], fields)
      return e.data
    })
  }

  /**
   * 移动到，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const move = (row) => {
    const { single, value, success } = useConfirmData(row, channel.title, '移动', '移动')
    useConfrimDialog({
      header: '移动到',
      form: SCategoryTree,
      formOptions: { type: channel.name },
      onConfirm: (categoryId) => {
        return api.move(categoryId, value).then(e => {
          MessagePlugin.success(e?.message || success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 删除课程，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const remove = (row) => {
    const { value, message, success } = useConfirmData(row, channel.title, '删除')
    useConfrimDialog({
      header: `删除${channel.title}`,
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
   * 创建子版本
   *
   * @param object row
   * @return Promise
   */
  const newVersion = (row) => {
    useConfrimDialog({
      header: '添加子版本',
      form: VersionForm,
      formOptions: { row },
      width: 400,
      onConfirm: (value) => {
        return api.newVersion(row.id, value).then(e => {
          MessagePlugin.success(e?.message)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 创建课程 
   *
   * @param object row
   * @return Promise
   */
  const create = (data) => {
    channel?.type && (data.courseType = channel.type)

    // 公开范围
    if (data.publicSetting == 1) {
      data.publicSettingIds = data.publicSettingIds.map(e => e.id)
    } else {
      data.publicSettingIds = []
    }

    return api.create(data).then(e => {
      const params = { id: e.data?.courseId }
      router.replace({ name: channel.CourseSummary, params })
    })
  }

  /**
   * 更新课程
   *
   * @parma int courseId 课程ID
   * @param object row
   * @return Promise
   */
  const update = (courseId, data) => {
    return api.update(courseId, data).then(e => {
      MessagePlugin.success(e?.message || '保存成功')
    })
  }

  /**
   * 添加或编辑跳转
   * 
   * @param object row 课程
   */
  const edit = (row, categoryId) => {
    if (row) {
      const params = { id: row.id }
      router.push({ name: channel.UpdateCourse, params })
    } else {
      router.push({ name: channel.CreateCourse })
    }
  }

  /**
   * 创建课程
   */
  const add = (categoryId) => {
    router.push({ name: channel.CreateCourse, query: categoryId ? { categoryId } : null })
  }

  /**
   * 数据预览
   * 
   * @param object row 课程
   */
  const view = (row) => {
    const params = { id: row.id }
    router.push({ name: channel.CourseCategory, params })
  }

  return {
    create, update, remove,
    move, edit, add, view,
    load, newVersion,
  }
}
