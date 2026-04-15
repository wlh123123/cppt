<script setup>
import config from '@/core/config'
import http from '@/core/http'
// import { useUserStore } from '@/store/user'

onLaunch((option) => {
  // 专业群ID
  const gid = option?.query?.gid || uni.getStorageSync(config.key) || 1
  if (gid > 0) {
    try {
      uni.setStorageSync(config.key, gid)
      if (gid > 1) {
        http.setBaseURL(http.config.baseURL + gid)
      }
    } catch(e) {}
  }
  // 刷新用户信息
  // await useUserStore().getInfo()
})
</script>

<style lang="scss">
  // /* uView库样式 */
  // @import "./uni_modules/vk-uview-ui/index.scss";
  /* 项目基础样式 */
  @import "./app.scss";
  // /* iconfont图标库 */
  // @import "./utils/iconfont.scss";
</style>