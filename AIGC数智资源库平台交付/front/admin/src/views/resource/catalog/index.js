import _ from 'lodash'
import { storeToRefs } from 'pinia'
import { useCatalogStore, cacheFields, convertToTree } from '@/store'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'
import { MessagePlugin } from 'tdesign-vue-next'
import * as Api from '@/api/catalog'

// 表单组件
import Form from './components/form.vue'
import AttrForm from './components/attr.vue'

// 所有编目
const store = useCatalogStore()
const { data } = storeToRefs(store)

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useLabel(onSuccess) {
  // 加载数据
  const load = async (params, force = false) => {
    await store.load(force)

    let list = _.cloneDeep(data.value)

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
  const add = () => edit()

  // 编辑
  const edit = (row) => {
    const id = row?.id
    useConfrimDialog({
      header: id ? '编辑编目' : '新建编目',
      form: Form,
      formOptions: { row },
      onConfirm: async (data) => {
        data.id = id
        data = reverseTransform(data, cacheFields.catalog)
        
        if (id) {
          return Api.update(row.id, data).then(onSuccess)
        } else {
          return Api.create(data).then(onSuccess)
        }
      }
    })
  }

  // 删除
  const remove = (row) => {
    const { single, message, value } = useConfirmData(row, '编目', '删除')
    useConfrimDialog({
      header: '删除编目',
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return Api.remove(value).then(onSuccess)
      }
    })
  }

  return { load, add, edit, remove }
}

// 编辑表单
export const openAttrForm = (attr) => {
  return useConfrimDialog({
    header: attr ? '编辑属性' : '新建属性',
    form: AttrForm,
    formOptions: { attr },
    width: 500
  })
}
