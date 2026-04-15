<script setup>
import { PhBookBookmark, PhBooks } from '@phosphor-icons/vue'
import { formatDate } from '@/utils/filters'
import { useUserStore } from '@/store'
import useDashboardApi from '@/api/dashboard'
import chartPie from './components/pie.vue'
import chartCloudTags from './components/tags.vue'
import cardView from './components/card.vue'
import uploadView from '../resource/upload/index.vue'
import approvalView from '../resource/approval/index.vue'

const api = useDashboardApi()

const user = useUserStore().userInfo

const recents = ref()
const repositories = ref()
const capacity = ref()
const labels = ref()
const pieData = computed(() => {
  return repositories.value?.map(e => ({name: e.library_name, value: e.resource_count }))
})

// api.getCapacity().then(e => {
//   capacity.value = e.data
// })
api.getOverview(6).then(e => {
  repositories.value = (e.data?.rows || []).slice(0, 6)
})
api.getRecents({ limit: 15, scope: 'mine' }).then(e => {
  recents.value = e.data?.rows || []
})

// 资源操作
const resourceView = useTemplateRef('resource')
</script>

<template>
  <s-page class="page-dashboard">
    <!-- 头部 -->
    <card-view title="子库概览">
      <div class="page-dashboard-repository">
        <!-- <chart-pie v-if="pieData" :data="pieData" class="page-dashboard-repository-pie" :style="{order: (pieData.length/2)}" /> -->
        <div v-for="(item, order) in repositories" class="page-dashboard-repository-item" :style="{order}">
          <t-statistic :title="item.library_name" :value="item.resource_count">
            <template #extra>
              <t-space :size="4" align="center">
                <ph-timer />
                <span>最近更新：{{ formatDate(item.last_resource_time, 'YYYY.MM.DD HH:mm:ss') }}</span>
              </t-space>
            </template>
          </t-statistic>
        </div>
      </div>
    </card-view>

    <div class="page-dashboard-block">
      <card-view v-if="$hasRole('admin')">        
        <approval-view ref="resource" inline />
      </card-view>
      <card-view v-else>
        <upload-view ref="resource" inline />
      </card-view>

      <div class="page-dashboard-block-right">
        <card-view title="热门标签">
          <chart-cloud-tags class="page-dashboard-cloud-tags" />
        </card-view>

        <card-view title="最近操作">
        </card-view>
      </div>
    </div>

    <!-- 内容 -->
    <!-- <div class="page-dashboard-block">
      <card-view title="容量预警">
        <div class="page-dashboard-capacity">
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
        <t-space :size="16">
          <s-avatar :name="userInfo.name" :avatar="userInfo.headUrl" size="large" />
          
          <t-space :size="8" direction="vertical">
            <t-space align="center">
              <h5>{{ userInfo.name }}</h5>
            </t-space>

            <t-space :size="8" align="center">
              <span>所在组织</span>
              <div>{{ userInfo.deptList.map(e => e.name).join('｜') }}</div>
            </t-space>

            <t-space :size="8" align="center">
              <span>账号</span>
              <div>{{ userInfo.username }}</div>
            </t-space>
          </t-space>
        </t-space>
      </card-view>
    </div> -->
  </s-page>
</template>

<style lang="less" scoped>
.page-dashboard {
  height: 100%;
  background: var(--td-gray-color-2);

  &-repository {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    &-pie {
      text-align: center;
      width: 160px;
      height: 130px;
    }
    &-item {
      flex: auto;
      padding: 16px;
      border-radius: 12px;
      border: 1px solid var(--td-gray-color-3);
      box-shadow: 0px 2px 4px -2px #1717170F;
      box-shadow: 0px 4px 8px -2px #1717171A;
    }
  }

  &-capacity {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }

  &-user {
    display: flex;
    gap: 8px;
  }

  // &-repository {
  //   padding: 20px;
  //   margin-bottom: 16px;
  //   border-radius: 16px;
  //   background: var(--td-bg-color-container);
  //   &-title {
  //     padding-bottom: 20px;
  //   }
  //   &-item {
  //     padding: 16px;
  //     border-radius: 12px;
  //     border: 1px solid var(--td-gray-color-3);
  //     box-shadow: 0px 2px 4px -2px #1717170F;
  //     box-shadow: 0px 4px 8px -2px #1717171A;
  //   }
  // }

  &-block {
    display: flex;
    // flex-wrap: wrap;
    gap: 16px;
    &-right {
      flex-shrink: 0;
      width: 30%;
      min-width: 250px;
      max-width: 500px;
    }
  }

  &-cloud-tags {
    width: 100%;
    height: 250px;
  }
}
</style>
