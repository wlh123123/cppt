<script setup>
import { Button, Tag } from 'tdesign-vue-next'

const emit = defineEmits(['click'])
const props = defineProps({
  label: String,
  icon: [String, Object],
  suffix: [String, Object],
  slash: Boolean, // 图标加斜线浮层
  iconTip: String,
  theme: {
    type: String,
    default: 'default'
  },
  // size: {
  //   type: String,
  //   default: 'small'
  // },
  danger: Boolean, // 是否警示样式，优先级高于theme
  showLoading: Boolean, // 按钮loading时会覆盖icon，所以默认不显示
  iconWeight: String,// 继承icon属性
  iconColor: String, //
  click: Function,
  isTag: Boolean,
})

// 默认default，如果是在<s-page-batch-bar>里面则优先
const btnTheme = props.danger ? 'danger' : inject('button-theme', props.theme)

// 按钮圆角：纯图标用圆形
const shape = computed(() => props.label ? 'round' : 'circle')

// loading时按钮不可用
const loading = ref(false)

// 点击事件
const onClick = async (event) => {
  loading.value = true
  try {
    if (props.click) {
      await props.click(event)
    } else {
      emit('click', event)
    }
  } catch(e) {}
  loading.value = false
}
</script>

<template>
  <component :is="isTag ? Tag : Button"
    :theme="btnTheme"
    :loading="showLoading && loading"
    :disabled="loading"
    :shape="shape"
    :variant="isTag ? 'light' : 'text'"
    @click="onClick"
    class="s-button"
  >
    <template v-if="icon" #icon>
      <div class="t-icon" :class="{ slash }">
        <t-tooltip :content="iconTip">
          <component :is="icon" :weight="iconWeight" :style="{color: iconColor}" class="" />
        </t-tooltip>
      </div>
    </template>
    <template v-if="suffix" #suffix>
      <div class="t-icon" :class="{ slash }">
        <t-tooltip :content="iconTip">
          <component :is="suffix" :weight="iconWeight" :style="{color: iconColor}" class="" />
        </t-tooltip>
      </div>
    </template>
    <span v-if="label">{{ label }}</span>
  </component>
</template>

<style lang="less" scoped>
.s-button {
  cursor: pointer;
}
.t-icon {
  position: relative;

  // 图标加斜线浮层：主要是兼容两个图标取消收藏和取消归档
  &.slash:after {
    content: '';
    width: 100%;
    height: 1px;
    background: currentColor;
    position: absolute;
    border-radius: 2px;
    margin-left: -1px;
    margin-top: calc(50% - 1px);
    transform: rotate(-45deg);
    border: 0.5px solid white;
  }
}
</style>
