<script setup>
const form = useTemplateRef('form')

const props = defineProps({
  data: {
    type: Object,
    default: () => ({})
  },
  format: {
    type: Function,
    default: () => props.data
  }
})

const validate = () => {
  if (true !== await form.value.validate()) throw undefined
  return props.format()
}
</script>

<template>
  <t-form ref="form" :data="data">
    <!-- 动态透传所有插槽 -->
    <template v-for="(_, name) in $slots" #[name]="slotData">
      <slot :name="name" v-bind="slotData || {}"></slot>
    </template>
  </t-form>
</template>
