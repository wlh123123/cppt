import router from '@/router'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform } from '@/utils/transformer'
import { MessagePlugin } from 'tdesign-vue-next'

// 数据接口
import useCourseStudentApi from '@/api/course/student'

// 弹框：选择学生
import StudentPicker from '../../components/student/index.vue'

// 字段映射
const fields = {
  id: 'studentId',
  name: 'studentName',
}

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useStudent(courseId, onSuccess) {
  // 学生接口
  const api = useCourseStudentApi(courseId)

  /**
   * 加载学生列表
   * 
   * @return Promise
   */
  const load = (params) => {
    return api.getList(params).then(e => {
      let { total, page, items: rows } = e?.data
      rows = transform(rows || [], fields)
      rows = rows.map(e => {
        e.group = e.group.filter(g => g.id)
        return e
      })
      return { total, page, rows }
    })
  }

  /**
   * 添加学生
   * 
   * @param int groupId 分组ID
   * @return Promise
   */
  const add = (groupId = 0) => {
    useConfrimDialog({
      header: '添加学生',
      form: StudentPicker,
      formOptions: { },
      width: 720,
      onConfirm: (data) => {
        const students = data.map(e => e.id)
        return api.create(groupId, students).then(e => {
          MessagePlugin.success(e?.message || '添加成功')
          onSuccess(e)
        })
      }
    })
  }

  /**
   * 移动到，支持批量
   * 
   * @param object|array row 学生
   * @return Promise
   */
  const move = (row, from, to) => {
    const { value, message, success } = useConfirmData(row, '学生', '移动', '移动')
    useConfrimDialog({
      header: `移动到【${to.name}】`,
      body: message,
      width: 400,
      onConfirm: () => {
        return api.move(from, to.id, value).then(e => {
          MessagePlugin.success(e?.message || success)
          onSuccess(e)
        })
      }
    })
  }

  /**
   * 删除学生，支持批量
   * 
   * @param object|array row 学生
   * @param int groupId 从哪个分组删除
   * @return Promise
   */
  const remove = (row, groupId = 0) => {
    const { value, message, success } = useConfirmData(row, '学生', '删除')
    useConfrimDialog({
      header: '删除学生',
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return api.remove(groupId, value).then(e => {
          MessagePlugin.success(e?.message || success)
          onSuccess(e)
        })
      }
    })
  }

  // 返回可操作方法
  return { load, add, move, remove }
}