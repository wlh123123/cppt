<script setup>
const props = defineProps({
  justify: {
    type: String,
    default: 'initial'
  },
  align: {
    type: String,
    default: 'initial'
  },
  content: {
    type: String,
    default: 'initial'
  },
  self: {
    type: String,
    default: 'initial'
  },
  gap: {
    type: Number,
    default: 0
  },
  inline: Boolean,//是否行内
  column: Boolean,//垂直
  wrap: Boolean,//换行
  fill: Boolean,//填充
  auto: Boolean,//占满大小
  fit: Boolean,//元素本身大小
})

// 格式化，支持对justify-content等4个的参数简写
const format = e => {
  const nameMap = {
    start: 'flex-start',
    end: 'flex-end',
    between: 'space-between',
    around: 'space-around',
    evenly: 'space-evenly'
  }
  return nameMap[e] ?? e
}
</script>

<template>
  <div class="flex"
    :class="{
      inline: props.inline,
      column: props.column,
      wrap: props.wrap,
      fill: props.fill,
      auto: props.auto,
      fit: props.fit,
    }"
    :style="{
      gap: `${props.gap}px`,
      justifyContent: format(props.justify),
      alignItems: format(props.align),
      // alignContent: format(props.content),
      alignSelf: format(props.self),
    }">
    <slot/>
  </div>
</template>

<style lang="less" scoped>
.flex {
  display: -webkit-flex;
  display: flex;
  &.inline { display: inline-flex }

  &.wrap {flex-wrap: wrap}
  &.fill {flex: 1}
  &.fit {flex: none/*0 0 auto*/}
  &.auto {flex: auto/*1 1 auto*/}
  &.column {flex-direction: column}
}
</style>