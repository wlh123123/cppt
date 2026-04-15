<script setup>
import { getCatalogs, getCatalog } from '@/api/catalog'

// 数据
const model = defineModel()

// 可选参数
const props = defineProps({
  param: Object,
})

// 编目数据
const catalog = ref()
// 加载数据
getCatalogs().then(e => {
  catalog.value = e?.data || []
})

// 折叠面板控制
const activeKey = ref([])

// 属性变化，选中与取消选择的时候
const attributes = {}
const change = (catalogId, attributeId, option, checked) => {
  // 反选
  if (!checked) {
    attributes[attributeId].attributeValues = attributes[attributeId].attributeValues.filter(e => e != option)
  } else {
    // 所有属性
    if (attributes.hasOwnProperty(attributeId)) {
      attributes[attributeId].attributeValues.push(option)
    } else {
      attributes[attributeId] = {
        catalogId,
        attributeId,
        attributeValues: [option]
      }
    }
  }

  // 重新组装
  const catalogs = {}
  Object.values(attributes).filter(attr => {
    return attr.attributeValues.length > 0
  })
  .map(attr => {
    const { catalogId, attributeId, attributeValues } = attr
    if (catalogs.hasOwnProperty(catalogId)) {
      catalogs[catalogId].attributeValues.push({attributeId, attributeValues})
    } else {
      catalogs[catalogId] = {
        catalogId,
        attributeValues: [ {attributeId, attributeValues} ]
      }
    }
  })

  // 赋值后重新搜索
  model.value = Object.values(catalogs)
}

// 禁止透传
defineOptions({ inheritAttrs: false })
</script>

<template>
  <div class="group">

    <!-- 编目 -->
    <a-collapse v-model:activeKey="activeKey" ghost>
      <a-collapse-panel v-for="cata in catalog" :key="cata.catalogId" :header="cata.catalogName">

        <!-- 属性 -->
        <a-collapse expand-icon-position="end" ghost>
          <template v-for="attr in cata.attributes">
            <a-collapse-panel
              v-if="attr.options?.length && attr.type != 'input'"
              :key="attr.attributeId"
              :header="attr.attributeName">
              <!-- 属性值 -->
              <flex :gap="8" column>
                <a-checkbox v-for="option in attr.options"
                  @change="e => change(cata.catalogId, attr.attributeId, option.value, e.target.checked)">
                  <flex :gap="8" justify="between" align="center" class="checkbox-content">
                    <a-typography-text :content="option.value" class="title" ellipsis />
                    <!-- <a-tag v-if="option.total" :bordered="false" :color="model.includes(option.id)?'geekblue':''">{{ option.total }}</a-tag> -->
                  </flex>
                </a-checkbox>
              </flex>
            </a-collapse-panel>
          </template>

          <!-- 二级箭头 -->
          <template #expandIcon="{ isActive }">
            <span>
              <ph-caret-right weight="bold" :style="{transform:isActive?'rotate(90deg)':''}" />
            </span>
          </template>
        </a-collapse>
      </a-collapse-panel>

      <!-- 一级箭头 -->
      <template #expandIcon="{ isActive }">
        <span>
          <ph-caret-right weight="fill" :style="{transform:isActive?'rotate(90deg)':''}" />
        </span>
      </template>
    </a-collapse>
  </div>
</template>

<style lang="less" scoped>
.group {
  display: block;
  width: 100%;
  max-width: 240px;

  .ant-collapse {
    display: flex;
    flex-direction: column;
    gap: 12px;

    .ant-collapse-item {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    :deep(.ant-collapse-header) {
      align-items: center;
      line-height: 28px;
      font-size: 14px;
      font-weight: 500;
      padding: 4px 8px;
      border-radius: 6px;
      background: #F1F5F9;

      .ant-collapse-expand-icon {
        padding: 0;
        order: 1;
        flex-shrink: 0;
        font-size: 12px !important;
        color: #475569;
        padding-inline-start: 6px;
      }
      .ant-collapse-header-text {
        flex: 1;
      }
    }
    :deep(.ant-collapse-content-box) {
      padding: 0px !important;
    }

    // 第二层：属性
    .ant-collapse {
      gap: 8px;
      .ant-collapse-item {
        gap: 8px;
      }
      :deep(.ant-collapse-header) {
        background: transparent;
      }
      :deep(.ant-collapse-content-box) {
        padding: 0px 8px !important;
      }
    }
  }

  // 属性项复选框左右结构
  .ant-checkbox-wrapper {
    display: flex;
    line-height: 24px;

    .title {
      flex: 1
    }

    >:not(.ant-checkbox) {
      display: flex;
      flex: 1;
      padding-right: 0;
      width: 100%;
      overflow: hidden;
    }

    .ant-tag {
      margin-right: 0;
    }

    &-checked {
      color: #4F46E5;
    }

    .checkbox-content {
      flex: 1;
      width: 100%;
      overflow: hidden;
    }
  }

}
</style>
