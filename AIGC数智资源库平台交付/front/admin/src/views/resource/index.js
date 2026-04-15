import router from '@/router'
import * as Api from '@/api/repository'
import { useConfrimDialog, useConfirmData, useDownload } from '@/composables'
import { transform, reverseTransform } from '@/utils/transformer'
import { MessagePlugin } from 'tdesign-vue-next'

// 表单组件
import RejectForm from './components/resource/reject.vue'
import FolderForm from './components/resource/folder.vue'
import FileForm from './components/resource/file.vue'
import SCategoryTree from '@/components/category/SCategoryTree.vue'
import SCatalogTree from '@/components/resource/catalog/SCatalogTree.vue'

// 资源库文件字段映射
const defaultMapping = {
  id: 'itemId',
  name: 'itemName',
  type: 'fileType',
  repositoryId: 'resource_library_id',
  
  fileSize: 'fileSize',
  createBy: 'createBy',
  updateTime: 'updateTime',
}

// 其它类型资源文件字段映射
const fields = {
  id: 'resourceId',
  name: 'resourceName',
  type: 'fileType',
}

// 资源类型请求接口
const resourceApiMapping = {
  default: Api.getResourceItems,
  archive: Api.getArchivedResources,
  favorite: Api.getFavoritedResources,
  audit: Api.getAuditResources,
  upload: Api.getMyResources
}

// 使用方法
const useResourceApi = (type, value) => {
  return {
    // 请求方法
    method: resourceApiMapping[type] || null,
    // 字段映射
    mapping: fields
  }
}

/**
 * 
 * @param function onSuccess 操作成功回调函数
 * @return object
 */
export default function useResource(onSuccess) {
  // 加载资源库文件列表
  const load = (id, params) => {
    return Api.getResourceItems(id, params).then(e => {
      let { total, page, items: rows } = e?.data
      rows = transform(rows || [], defaultMapping)
            .map((e,index) => Object.assign(e, { rowKey: index }))
      return { total, page, rows }
    })
  }

  // 加载其它资源列表
  const loadResource = (params, type = 'default', extra = null) => {
    const { method, mapping } = useResourceApi(type)
    return method(params, extra).then(e => {
      let { total, page, items: rows } = e?.data
      rows = transform(rows || [], fields)
      return { total, page, rows }
    })
  }

  /**
   * 审批通过，支持批量
   * 
   * @param object|array row 资源
   * @return Promise
   */
  const approve = (row) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '通过', '审批通过')
    useConfrimDialog({
      header: '审批通过',
      body: message,
      width: 400,
      onConfirm: () => {
        return Api.batchAudit(value).then(e => {
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 审批拒绝，支持批量
   * 
   * @param object|array row 资源
   * @return Promise
   */
  const reject = (row) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '拒绝', '审批拒绝')
    useConfrimDialog({
      header: '审批拒绝',
      form: RejectForm,
      formOptions: { message },
      confirmBtn: { theme: 'danger' },
      onConfirm: (remark) => {
        return Api.batchAudit(value, remark).then(e => {
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 归档，支持批量
   * 
   * @param object|array row 资源
   * @return Promise
   */
  const archive = async (row) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '归档')
    useConfrimDialog({
      header: '归档资源',
      body: message,
      onConfirm: () => {
        return Api.batchArchive(value).then(e => {
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 取消归档，支持批量
   * 
   * @param object|array row 资源
   * @return Promise
   */
  const unarchive = (row) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '取消已归档的', '取消归档')
    useConfrimDialog({
      header: '取消归档',
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return Api.batchArchive(value, false).then(e => {
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 收藏，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const favorite = (row) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '收藏')
    return Api.batchFavorite(value).then(e => {
      row.favorite = true
      MessagePlugin.success(success)
      onSuccess && onSuccess(e)
    })
  }

  /**
   * 取消收藏，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const unfavorite = (row) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '取消我收藏的', '取消收藏')
    useConfrimDialog({
      header: '取消收藏',
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return Api.batchFavorite(value, false).then(e => {
          row.favorite = false
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 编辑标签，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const setLabel = (row, overwrite = false) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '设置标签', '设置标签')
    useConfrimDialog({
      header: '批量设置标签',
      form: SCategoryTree,
      formOptions: { type: 'label', checkable: true, expandAll: true },
      // width: 500,
      onConfirm: (data) => {
        const labels = data.map(e => e.id)
        return Api.batchLabels(value, labels, overwrite).then(e => {
          MessagePlugin.success(e.message)
          onSuccess && onSuccess(e)
        })
      },
      onFail: (error) => {
        error == 'empty' && MessagePlugin.warning('请选择标签')
      }
    })
  }

  /**
   * 编辑编目，支持批量
   * 
   * @param object|array row
   * @return Promise
   */
  const setCatalog = (row) => {
    const { single, value, message, success } = useConfirmData(row, '素材', '设置编目', '设置编目')
    useConfrimDialog({
      header: '批量设置编目',
      form: SCatalogTree,
      formOptions: { editable: true, dialog: true },
      width: 450,
      onConfirm: ({ data, overwrite }) => {
        const catalogs = data.map(cata => {
          return {
            catalogId: cata.catalogId,
            attributeValues: cata?.attributes?.map(attr => ({
              attributeId: attr.attributeId,
              attributeValue: Array.isArray(attr.attributeValue) ? attr.attributeValue : [attr.attributeValue]
            }))
          }
        })

        return Api.batchCatalogs(value, catalogs, overwrite).then(e => {
          MessagePlugin.success(e.message)
          onSuccess && onSuccess(e)
        })
      },
      onFail: (error) => {
        error == 'empty' && MessagePlugin.warning('请设置编目')
      }
    })
  }

  /**
   * 修改文件名
   * 
   * @param object row
   * @return Promise
   */
  const rename = (row) => {
    const id = row.id
    useConfrimDialog({
      header: '文件重命名',
      form: FileForm,
      formOptions: { name: row.name },
      width: 400,
      onConfirm: (name) => {
        return Api.rename(row, name).then(onSuccess)
      }
    })
  }

  /**
   * 新建文件夹
   * 
   * @param int folderId 所在父级文件夹ID
   * @param int repository 目标资源库ID
   * @return Promise
   */
  const newFolder = (folderId, repository) => {
    useConfrimDialog({
      header: '新建文件夹',
      form: FileForm,
      width: 400,
      onConfirm: (name) => {
        return Api.createFolder(name, repository.id, folderId).then(e => {
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 复制到，支持批量
   * 
   * @param object|array row 资源
   * @param int repository 目标资源库ID
   * @return Promise
   */
  const copy = (row, repository) => {
    const { single, value, success } = useConfirmData(row, '素材', '复制', '复制')
    useConfrimDialog({
      header: '复制到',
      form: FolderForm,
      formOptions: { repository },
      onConfirm: (data) => {
        const extra = {
          targetFolderId: data.pathId,
          targetLibraryId: data.repositoryId,
          sourceLibraryId: repository.id
        }
        return Api.batchOperate(row, 'copy', extra).then(e => {
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 移动到，支持批量
   * 
   * @param object|array row 资源
   * @param int repository 目标资源库ID
   * @return Promise
   */
  const move = (row, repository) => {
    const { single, value, success } = useConfirmData(row, '素材', '移动', '移动')
    useConfrimDialog({
      header: '移动到',
      form: FolderForm,
      formOptions: { repository },
      onConfirm: (data) => {
        const extra = {
          targetFolderId: data.pathId,
          targetLibraryId: data.repositoryId,
          sourceLibraryId: repository.id
        }
        return Api.batchOperate(row, 'move', extra).then(e => {
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 删除资源，支持批量
   * 
   * @param object|array row 资源
   * @return Promise
   */
  const remove = (row) => {
    const { value, message, success } = useConfirmData(row, '素材', '删除')
    useConfrimDialog({
      header: '删除资源',
      body: message,
      confirmBtn: { theme: 'danger' },
      width: 400,
      onConfirm: () => {
        return Api.batchOperate(row, 'delete').then(e => {
          MessagePlugin.success(success)
          onSuccess && onSuccess(e)
        })
      }
    })
  }

  /**
   * 资源下载，支持批量
   * 
   * @todo 可能需要友好提示资源过大下载太久，可以用弹框
   * @param object|array row 资源
   * @return Promise
   */
  const download = (row) => {
    if (row.auditStatus == 3) {
      return MessagePlugin.warning('正在处理文件，请稍后再试')
    }
    const { value } = useConfirmData(row)
    return useDownload().download(value).then(onSuccess)
  }

  // 编辑资源
  const preview = (row) => {
    if (row.auditStatus == 3) {
      return MessagePlugin.warning('正在处理文件，请稍后再试')
    }
    const params = { id: row.id }
    router.push({name: 'PreviewResource', params})
  }

  return {
    approve, reject, archive, unarchive,
    favorite, unfavorite,
    copy, move, remove, rename, newFolder,
    load, loadResource,
    download, preview,
    setLabel, setCatalog,
  }
}
