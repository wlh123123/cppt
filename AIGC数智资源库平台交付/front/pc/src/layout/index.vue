<script setup>
import navbar from './components/navbar'
</script>

<template>
  <flex column fill style="min-height: 100vh">
    <navbar />
    <router-view v-slot="{ Component, route }">
      <!-- <keep-alive>
        <component :is="Component" :key="route.path" />
      </keep-alive> -->
      <keep-alive>
        <component v-if="route.meta.keepAlive" :is="Component" :key="route.path"/>
      </keep-alive>
      <component v-if="!route.meta.keepAlive" :is="Component" :key="route.path"/>
    </router-view>
  </flex>
</template>

<style lang="less" scoped>
</style>