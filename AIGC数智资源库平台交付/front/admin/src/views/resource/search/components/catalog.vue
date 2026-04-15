<script setup>
import { getCatalogsEnabled } from '@/api/catalog'

// 数据
const model = defineModel()

// 获取数据
const data = ref()
getCatalogsEnabled().then(e => {
  data.value = e?.data || []
})

// {"keyword":"A","catalogs":[{"catalogId":49,"attributeValues":[{"attributeId":146,"attributeValues":["2","1"]}]},{"catalogId":48,"attributeValues":[{"attributeId":154,"attributeValues":["广东","河南,"]}]}],"tagIds":[77,80,79],"range":"0","page":1,"pageSize":20}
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
</script>

<template>
  <t-collapse class="catalog" expand-icon-placement="right" borderless>
    <t-collapse-panel v-for="cata in data" :header="cata.catalogName">
      <!-- <template #expandIcon="expanded">
        <ph-caret-down v-if="expanded" weight="fill" />
        <ph-caret-right v-else weight="fill" />
      </template> -->
      <template v-for="attr in cata.attributes">
        <t-collapse class="catalog-attr" expand-icon-placement="right" borderless>
          <t-collapse-panel v-if="attr.options?.length && attr.type != 'input'" :header="attr.attributeName">
              <div v-for="option in attr.options" class="catalog-attr-checkbox">
                <t-checkbox @change="checked => change(cata.catalogId, attr.attributeId, option.value, checked)">{{ option.value }}</t-checkbox>
                <span class="catalog-attr-total"><!--标签--></span>
              </div>
          </t-collapse-panel>
        </t-collapse>
      </template>
    </t-collapse-panel>
  </t-collapse>
</template>

<style lang="less" scoped>
.catalog {
  display: block;

  &-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  :deep(.t-collapse-panel__header) {
    padding: 6px 8px !important;
    background: var(--td-gray-color-1);
    border-radius: 6px;
    margin: 4px 0;

    max-width: 100%;
    white-space: nowrap;
    text-overflow: ellipsis;
    overflow: hidden;
  }
  :deep(.t-collapse-panel__content) {
    padding: 4px 0 !important;
  }

  &-attr {
    :deep(.t-collapse-panel__header) {
      padding: 0 8px !important;
      background: none;
    }
    :deep(.t-collapse-panel__content) {
      padding: 4px 0 !important;
    }
    &-total {
      flex-shrink: 1;
      padding-left: 12px;
    }
    &-checkbox {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 4px 8px;

      .t-checkbox {
        flex: 1;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;

        :deep(.t-checkbox__label) {
          white-space: nowrap;
          text-overflow: ellipsis;
          overflow: hidden;
        }
      }
    }
  }
}
</style>