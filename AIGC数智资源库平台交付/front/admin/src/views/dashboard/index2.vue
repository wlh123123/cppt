<script setup>
import { PhBookBookmark, PhBooks } from '@phosphor-icons/vue'
import { formatDate } from '@/utils/filters'
import { useUserStore } from '@/store'
import useDashboardApi from '@/api/dashboard'
import cloudTags from './components/tags.vue'
import cardView from './components/card.vue'

const api = useDashboardApi()

const recents = ref()
const repositories = ref()
const capacity = ref()
const labels = ref()
const userInfo = useUserStore().userInfo

api.getCapacity().then(e => {
  capacity.value = e.data
})
api.getOverview().then(e => {
  repositories.value = e.data?.rows || []
})
api.getRecents({ limit: 15, scope: 'mine' }).then(e => {
  recents.value = e.data?.rows || []
})
// api.getLabels().then(e => {
//   labels.value = e.data
// })
</script>

<template>
  <s-page class="page-dashboard">
    <!-- 头部 -->
    <card-view title="子库概览">
      <t-space :gap="20" align="center" break-line>
        <div v-for="repository in repositories" class="page-repository-item">
          <t-statistic :title="repository.library_name" :value="repository.resource_count">
            <template #extra>
              <t-space :size="4" align="center">
                <ph-timer />
                <span>最近更新：{{ formatDate(repository.last_resource_time, 'YYYY.MM.DD HH:mm:ss') }}</span>
              </t-space>
            </template>
          </t-statistic>
        </div>
      </t-space>
    </card-view>

    <!-- 内容 -->
    <div class="page-body">
      <card-view title="容量预警">
        <div class="page-repository-capacity">
          <t-progress theme="circle" :percentage="30" :size="'medium'" />
          <div class="capacity">
            <div class="capacity-item">
              <ph-dot />
              <span>剩余容量：215GB</span>
            </div>
            <div class="capacity-item">
              <ph-dot />
              <span>已用容量：215GB</span>
            </div>
          </div>
        </div>
      </card-view>

      <card-view title="个人信息">
        <div class="page-dashboard-userin">
          
        </div>
        {{ userInfo }}
      </card-view>
    </div>

    <card-view title="资源列表">
      <div v-if="userInfo.username == 'admin'">资源审核</div>
      <div v-else>我的上传</div>
    </card-view>

    <card-view title="热门标签">
      <cloud-tags class="page-cloud-tags" />
    </card-view>

    <card-view title="最近操作">
    </card-view>
  </s-page>
</template>

<style lang="less" scoped>
.page {
  &-dashboard {
    height: 100%;
    // padding: 20px;
    background: var(--td-gray-color-2);
  }
  &-repository {
    padding: 20px;
    margin-bottom: 16px;
    border-radius: 16px;
    background: var(--td-bg-color-container);
    &-title {
      padding-bottom: 20px;
    }
    &-item {
      padding: 16px;
      border-radius: 12px;
      border: 1px solid var(--td-gray-color-3);
      box-shadow: 0px 2px 4px -2px #1717170F;
      box-shadow: 0px 4px 8px -2px #1717171A;
    }

    &-capacity {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
    }
  }

  &-body {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    &-content {
      flex: 1;
    }
    &-sider {
      width: 30%;
      min-width: 250px;
      max-width: 500px;
    }
  }

  &-cloud-tags {
    width: 100%;
    height: 300px;
  }
}
</style>
