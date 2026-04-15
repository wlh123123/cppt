import { useRepositoryStore, cacheFields } from '@/store'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'
import * as Api from '@/api/repository'

// 表单组件
import Form from './form.vue'

// 所有资源库
const store = useRepositoryStore()
const { data } = storeToRefs(store)

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useResource(onSuccess) {
  // 加载数据
  const load = async (force = false) => {
    await store.load(force)
    return data.value
  }

  // 添加资源库
  const add = () => edit()

  // 编辑资源库
  const edit = (row) => {
    const isEdit = row?.id
    useConfrimDialog({
      header: isEdit ? '编辑素材库' : '添加素材库',
      form: Form,
      formOptions: { row },
      width: 350,
      onConfirm: (data) => {
        data.id = row?.id
        data = reverseTransform(data, cacheFields.repository)

        // 接口请求
        if (isEdit) {
          Api.updateRepository(data).then(onSuccess)
        } else {
          Api.createRepository(data).then(onSuccess)
        }
      }
    })
  }

  // 删除资源库
  const remove = (row) => {
    const { message, value } = useConfirmData(row, '素材库', '删除')
    useConfrimDialog({
      header: `删除素材库`,
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        Api.deleteRepository(value).then(() => {
          onSuccess && onSuccess('remove')
        })
      }
    })
  }

  return { load, add, edit, remove }
}
