<script setup>
import { useUserStore } from '@/store'
import logo from '@/assets/logo.svg'
const open = ref(false)
const url = `${window.location.origin}/h5/?gid=${useUserStore().channel}`
</script>
<template>
  <div>
    <a-tooltip title="扫码进入移动端">
      <a @click="open = true" class="mobile">
        <ph-devices weight="duotone" />
      </a>
    </a-tooltip>
    <a-modal v-model:open="open" :width="300">
      <template #footer></template>
      <div class="qrcode">
        <a-qrcode
          error-level="H"
          :value="url"
          :icon="logo"
          :size="200"
        />
        <h5>扫码进入移动端</h5>
      </div>
    </a-modal>
  </div>
</template>

<style lang="less" scoped>
.mobile {
  flex: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  // height: 100%;
  aspect-ratio: 1/1;
  border-radius: 100px;
  background: var(--base-background-40, #FFFFFF66);
  border: 1px solid var(--greyscale-greyscale-50, #ECEFF3);
  font-size: 24px;
  color: var(--aigc-primary-color);
}
.qrcode {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 20px;
  padding: 20px 0 0;
}
</style>
