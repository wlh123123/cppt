<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

/**
 * CPPT 模块统一入口（演示/联调方案）
 *
 * 目的：
 * - 需求文档里的“试卷库/测评管理/阅卷/报告库/岗位模型/错题”等模块在仓库根目录有一套原型页面（html+js）。
 * - 这些页面已经对接 cppt-backend 的 /api/* 接口。
 * - 为了让“正式管理端工程”也能一键访问并完成前后端联调，这里用 iframe 做承载。
 *
 * 约定：
 * - 通过路由 meta.cpptPath 指定要打开的页面路径（相对 cppt-backend）。
 * - cppt-backend 侧需开启静态资源映射（application.yml 里 spring.web.resources.static-locations）。
 */
const route = useRoute()

const baseUrl = (import.meta.env.VITE_CPPT_WEB_URL || 'http://localhost:8080').replace(/\/$/, '')

const iframeSrc = computed(() => {
  const p = String(route.meta?.cpptPath || '').trim() || 'index.html'
  if (p.startsWith('http://') || p.startsWith('https://')) return p
  return `${baseUrl}/${p.replace(/^\//, '')}`
})
</script>

<template>
  <iframe :src="iframeSrc" frameborder="0" style="width:100%;height:100%" />
</template>
