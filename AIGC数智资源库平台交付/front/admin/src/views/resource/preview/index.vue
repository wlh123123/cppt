<script setup>
import {
  getResourceDetail,
  getResourceLabels,
  getResourceCatalogs,
  batchLabels,
  batchCatalogs,
} from '@/api/repository'
import { getResourcePreviewUrl } from '@/api/common'
import useResource from '../index'
import { useConfrimDialog, useConfirmData } from '@/composables'
import { MessagePlugin } from 'tdesign-vue-next'
import SCategoryTree from '@/components/category/SCategoryTree.vue'

const api = useResource()

const route = useRoute()
const router = useRouter()
const { id } = route.params
if (!id) { router.back() }

// 获取资源详情
const resource = ref()
let loaded = false

// 资源预览地址
const previewUrl = ref()

// 收藏和下载快捷时操作使用，api统一用{id, name}
const row = ref()
watch(resource, (value) => {
  if (value?.resourceId) {
    row.value = {
      id: value.resourceId,
      name: value.resourceName,
      favorite: value?.isFavorite == 1,
      audit: parseInt(value?.auditStatus)
    }
  }
})

// 获取资源编目
const catalogs = ref()
// 侦听变化
watch(catalogs, async () => {
  if (loaded) {
    const catalogsData = catalogs.value?.map(cata => {
      return {
        catalogId: cata.catalogId,
        attributeValues: cata?.attributes?.map(attr => ({
          attributeId: attr.attributeId,
          attributeValue: Array.isArray(attr.attributeValue) ? attr.attributeValue : [attr.attributeValue]
        }))
      }
    })
    await batchCatalogs([id], catalogsData, true/*覆盖模式*/).then(() => {
      MessagePlugin.success('已保存')
    })
  }
})
// 编目组件
// const catalogTree = useTemplateRef('catalogTree')

// 获取资源标签
const labels = ref()
// 侦听变化
watch(labels, async () => {
  if (loaded) {
    await batchLabels([id], labels.value.map(e => e.id), true/*覆盖模式*/).then(() => {
      MessagePlugin.success('已保存')
    })
  }
})
// 设置标签
const setLabel = () => {
  useConfrimDialog({
    header: '设置标签',
    form: SCategoryTree,
    formOptions: {
      type: 'label',
      modelValue: labels.value?.map(e => e.id),
      checkable: true,
      expandAll: true
    },
    onConfirm: (list) => {
      labels.value = list
    }
  })
}
// 删除标签
const deleteLabel = async(index) => {
  labels.value = labels.value?.filter((_,i) => i != index)
}

// iFrame全屏
const fullscreen = ref(false)

// 加载数据
onMounted(async () => {
  // Promise.all([
    // 编目
    await getResourceCatalogs(id).then(e => {
      catalogs.value = e.data?.map(cata => {
        const attributes = e.attributes?.map(attr => ({}))
        return {
          catalogId: cata.catalogId,
          catalogName: cata.catalogName,
          attributes: cata.attributeValues?.map(attr => ({
            attributeId: attr.attributeId,
            attributeName: attr.attributeName,
            attributeType: attr.attributeType,
            attributeValue: attr.attributeValue
          }))
        }
      })
    })
    // 标签
    await getResourceLabels(id).then(e => {
      labels.value = e.data?.map(e => ({ id: e.tagId, name: e.tagName, color: e.tagColor }))
    })
    await getResourceDetail(id).then(e => {
      resource.value = e.data
    })
    await getResourcePreviewUrl(id).then(e => {
      e && (previewUrl.value = e)
    })
  // ]).finally(() => {
    loaded = true
  // })
})
</script>

<template>
  <s-page v-if="resource?.resourceId" :title="resource?.resourceName" nav-back class="page-resource-preview" tight>
    <template #header-extra>
      <t-space :size="0" align="center">
        <s-button v-if="row?.favorite" label="取消收藏" icon="ph-star" icon-weight="fill" icon-color="var(--td-warning-color-6)" :click="() => api.unfavorite(row)" />
        <s-button v-else label="收藏" icon="ph-star" :click="() => api.favorite(row)" />
        <s-button label="下载" icon="ph-download-simple" :click="() => api.download(row)" show-loading />
        <t-space v-if="row.audit === 0 && $hasRole('admin')" :size="6" align="center" style="margin-left: 12px;">
          <t-button theme="primary" @click="api.approve(row)">
            <span>通过</span>
            <template #icon><ph-check class="t-icon" /></template>
          </t-button>
          <t-button theme="danger" @click="api.reject(row)">
            <span>拒绝</span>
            <template #icon><ph-x class="t-icon" /></template>
          </t-button>
        </t-space>
      </t-space>
    </template>

    <template #aside-right>
      <s-page-sider style="width:400px;padding-bottom: 16px">
        <!-- 基础信息 -->
        <t-descriptions
          title="基础信息"
          size="small"
          layout="vertical"
          table-layout="auto"
        >
          <t-descriptions-item label="文件名称">
            <div class="hoverable">
              <span>{{ resource.resourceName }}</span>
              <!-- <t-link theme="primary" hover="color" class="hoverable-content"
                @click="api.rename({id: resource.resourceId, name: resource.resourceName, type: resource.fileType})">
                <ph-pencil-simple-line class="t-icon" />
              </t-link> -->
            </div>
          </t-descriptions-item>
          <!-- <t-descriptions-item label="权限设置"></t-descriptions-item> -->
          <t-descriptions-item label="路径">
            <div class="hoverable">
              <span>{{ resource.filePath }}</span>
              <!-- <t-link theme="primary" hover="color" class="hoverable-content"
                @click="api.move({row: {id: resource.resourceId, name: resource.resourceName}, repository: {id: resource.resourceLibraryId }})">移到到</t-link> -->
            </div>
          </t-descriptions-item>
          <t-descriptions-item label="创建人"><s-avatar :user="resource.createBy" /></t-descriptions-item>
          <t-descriptions-item label="创建时间">{{ resource.createTime }}</t-descriptions-item>
          <!-- <t-descriptions-item label="浏览量">{{ resource.viewCount }}</t-descriptions-item> -->
          <t-descriptions-item label="下载量">{{ resource.downloadCount }}</t-descriptions-item>
        </t-descriptions>

        <!-- 标签 -->
        <div class="page-resource-preview-lead">
          <h4>标签</h4>
          <t-button theme="default" variant="outline" size="small" @click="setLabel">
            <template #icon><ph-plus /></template>
            <span>设置标签</span>
          </t-button>
        </div>
        <t-space :size="6" break-line>
          <t-tag
            v-for="(label, index) in labels"
            :color="label.color"
            variant="light"
            @close="deleteLabel(index)"
            closable
          >{{ label.name }}</t-tag>
        </t-space>

        <!-- 编目 -->
        <div class="page-resource-preview-lead">
          <h4>编目</h4>
          <t-button theme="default" variant="outline" size="small" @click="$refs.catalogTree.edit()">
            <template #icon><ph-plus /></template>
            <span>添加编目</span>
          </t-button>
        </div>
        <s-catalog-tree ref="catalogTree" v-model="catalogs" editable />
      </s-page-sider>
    </template>

    <!-- 文件预览区 -->
    <div v-if="previewUrl" class="fileview-container" :class="{ fullscreen }">
      <s-file-view ref="fileview" :url="previewUrl" />
      <t-button variant="outline" theme="default" shape="round" class="fullscreen-button" @click="fullscreen = !fullscreen">
        <span>{{fullscreen?'退出':''}}全屏</span>
        <template #icon><ph-corners-out class="t-icon" /></template>
      </t-button>
    </div>
  </s-page>
</template>

<style lang="less" scoped>
.page-resource-preview {
  &-header, &-title, &-lead {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 8px;
  }
  &-header {
    justify-content: space-between;
    padding: var(--td-comp-paddingTB-l)  var(--td-comp-paddingLR-m);
    border-bottom: 1px solid var(--td-gray-color-3);
    box-shadow: 0px 1px 2px 0px #1717170F;
    box-shadow: 0px 1px 3px 0px #1717171A;
  }

  &-lead {
    justify-content: space-between;
    padding: var(--td-comp-paddingTB-m) 0;
  }

  .t-descriptions {
    max-width: 100%;
    margin-top: var(--td-comp-margin-l);
  }

  .fileview-container {
    height: 100%;
  }
  .fullscreen {
    position: fixed; /* 固定定位 */
    top: 0;
    left: 0;
    width: 100vw; /* 视口宽度 */
    height: 100vh; /* 视口高度 */
    z-index: 9999; /* 确保在最上层，可按需调整 */

    &-button {
      position: absolute;
      top: 1em;
      right: 1em;
      border: 0;
    }
  }
}
</style>
