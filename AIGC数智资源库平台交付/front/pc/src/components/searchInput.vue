<script setup>
const emit = defineEmits(['enter'])
const model = defineModel()
defineProps({
  allowClear: Boolean,
  icon: String,
  suffix: String,
  small: Boolean
})

// 清除输入框
const clear = () => {
  model.value = null
  emit('enter')
}
</script>

<template>
  <a-input v-model:value="model" @press-enter="emit('enter')" class="search-input" :class="{ small }">
    <template #prefix>
      <ph-magnifying-glass class="search-input-icon" />
    </template>
    <template v-if="allowClear" #suffix>
      <ph-x-circle v-if="model" @click="clear()" class="anticon search-input-icon" />
    </template>
  </a-input>
</template>

<style lang="less" scoped>
.search-input {
  font-size: 16px;
  padding: 0 12px;
  line-height: 52px;
  border-radius: 120px;
  overflow: hidden;

  &.small {
    line-height: 40px;
    // padding-top: 8px;
    // padding-bottom: 8px;
  }

  &-icon {
    color: #94A3B8;
    font-size: 20px;

    &.anticon {
      cursor: pointer;
    }
  }
}
</style>
