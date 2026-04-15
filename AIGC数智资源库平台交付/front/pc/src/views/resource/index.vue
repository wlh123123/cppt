<script setup>
import fuzzy from '@/utils/fuzzy'
import router from '@/router'
import { getResourcePreviewUrl } from '@/api/common'
import { getResourceList, getRepositories, columns } from '@/api/resource'

const values = ref([])

// 过滤条件
const filter = reactive({
  keyword: null,
  libraryIds: null
  // catalogs: [],
  // tags: [],
})
const libraryId = computed(() => filter.libraryIds ? filter.libraryIds[0] : null)

// 搜索条件
const keyword = ref('')
const onSearch = () => filter.keyword = (keyword.value || null)

// 资源库列表
const repositories = ref([])
getRepositories().then(e => {
  repositories.value = e?.data || []
})

// 打开文件预览
const previewFile = (id) => {
  getResourcePreviewUrl(id).then(url => {
    url && window.open(url, 'fileviewer')
  })
}
</script>

<template>
  <div class="page-resource">
    <search-box v-model="keyword" @enter="onSearch" placeholder="请输入关键词搜索" allow-clear />

    <page-content>
      <template #sider>
        <aside class="select-none">
          <!-- 资源库列表 -->
          <div class="menu-buttons">
            <a :class="{ active: !libraryId }" @click="filter.libraryIds = null">全部</a>
            <!-- 循环每个资源库 -->
            <a v-for="item in repositories"
              :class="{ active: libraryId == item.libraryId }"
              @click="filter.libraryIds = [item.libraryId]"
            >{{ item.libraryName }}</a>
          </div>

          <!-- 编目筛选器 -->
          <!-- <catalog v-model="filter.catalogs" :param="{keyword: filter.keyword}" /> -->
        </aside>
      </template>

      <dynamic-table
        row-key="resourceId"
        v-model="values"
        v-model:filter="filter"
        :load="getResourceList"
        :columns="columns"
        sticky>
        <template #bodyCell="{ column, text, record }">
          <template v-if="column.dataIndex === 'resourceName'">
            <div class="resource-item">
              <a @click.prevent="previewFile(record.resourceId)" class="resource-item-title">{{ text }}</a>
              <div class="resource-item-download">
                <download-button :resource-id="record.resourceId" :name="text" />
              </div>
            </div>
          </template>
        </template>
        <template #total="{ total }">
          <a-typography-text>共{{ total }}个素材</a-typography-text>
        </template>
      </dynamic-table>

      <!-- 标签筛选器 -->
      <!-- <aside class="filter-tags select-none">
        <res-tags v-model="filter.tags" :param="{search: filter.search}" />
      </aside> -->
    </page-content>
  </div>
</template>

<style lang="less" scoped>
.page-resource {
  flex: 1;
  padding: 0 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;

  .resource-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    &-title {
      // flex: 1;
      text-overflow: ellipsis;
      white-space: nowrap;
      overflow: hidden;
    }
    &-download {
      flex-shrink: 0;
    }
  }

  // 左侧菜单
  .menu-buttons {
    display: flex;
    flex-direction: column;
    gap: 8px;
    a {
      display: block;
      padding: 8px 32px;
      border-radius: 100px;
      &:hover {
        background: var(--aigc-background-color);
      }
      &.active {
        font-weight: 500;
        background: var(--aigc-background-primary-color);
      }
    }
  }
}
</style>
