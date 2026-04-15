<script setup>
import router from '@/router'
import { getAuthUrl, loginByTicket } from '@/api/oauth'
import { useUserStore } from '@/store'

const route = useRoute()
const { channel } = route.params
const { redirect, ticket } = route.query

// 1.授权成功
if (ticket) {
  loginByTicket(ticket).then(e => {
    useUserStore().login(channel, e.data?.token).then(() => {
      if (redirect) {
        window.location.href = decodeURIComponent(redirect)
      } else {
        router.replace({ path: '/' })
      }
    })
  }).catch(e => {
    // 失败返回首页，由首页再次发起授权
    router.replace({ path: '/' })
  })
}
// 2.开始授权
else {
  // 调整回跳地址
  const { origin, pathname, href } = window.location
  const redirectUrl = (redirect && !redirect?.includes('/authorize')) ? href : (origin + pathname)

  // 获取单点登录授权地址
  getAuthUrl(redirectUrl).then(e => {
    window.location.href = e.data
  }).catch(e => {
    // 失败返回首页，由首页再次发起授权
    router.replace({ path: '/' })
  })
}
</script>

<template></template>
