import _ from 'lodash'
import { storeToRefs } from 'pinia'
import { useLabelStore, cacheFields, convertToTree } from '@/store'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'
import { MessagePlugin } from 'tdesign-vue-next'
import * as Api from '@/api/label'

// 表单组件
import Form from './components/form.vue'

// 所有标签
const store = useLabelStore()
const { data, flatList } = storeToRefs(store)

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useLabel(onSuccess) {
  // 加载数据
  const load = async (params, force = false) => {
    await store.load(force)

    let list = _.cloneDeep(flatList.value)

    if (params?.keyword) {
      const regex = new RegExp(params.keyword, 'i') // i表示不区分大小写
      list = list.filter(item => regex.test(item.name))
    }

    if (params?.sortField == 'updateTime') {
      list.sort((a, b) => a.updateTime - b.updateTime)
      if (params?.sortOrder == 1) {
        list.reverse()
      }
    } else if (params?.sortField == 'resourceCount') {
      list.sort((a, b) => a.resourceCount - b.resourceCount)
      if (params?.sortOrder == 1) {
        list.reverse()
      }
    }

    return convertToTree(list, 0)
  }

  // 添加
  const add = (row) => edit(row, false)

  // 编辑
  const edit = (row, isEdit = true) => {
    const parentId = isEdit ? (row?.parentId || null) : row?.id
    useConfrimDialog({
      header: isEdit ? '编辑标签' : '新建标签',
      form: Form,
      formOptions: { row: (isEdit ? row : null), parentId, labels: data.value },
      onConfirm: (data) => {
        data.id = row?.id
        data = reverseTransform(data, cacheFields.label)

        // 接口请求
        if (isEdit) {
          return Api.update(data).then(onSuccess)
        } else {
          return Api.create(data).then(onSuccess)
        }
      }
    })
  }

  // 删除
  const remove = (row) => {
    const { single, message, value } = useConfirmData(row, '标签', '删除')
    useConfrimDialog({
      header: '删除标签',
      body: () => row.child.length == 0 ? message : h('div', {
        style:{
          display:'flex',
          flexDirection:'column',
          gap:'10px'
        }
      }, [
        h('div', message),
        h('h4', {style: {color:'red',}}, '请注意：'),
        h('div', `您将删除一个父标签，这会导致其下的${row.child.length}个子标签也被一并删除。`),
        h('div', `请确认您的操作！`),
      ]),
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return Api.remove(value).then(onSuccess)
      }
    })
  }

  return { load, add, edit, remove }
}
