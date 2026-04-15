import { createApp } from 'vue'

import { store } from '@/store'
import directives from '@/directive'

import router from '@/router'
import '@/router/permission'

import { MessagePlugin } from 'tdesign-vue-next'
import PhosphorIcons from "@phosphor-icons/vue"
import 'tdesign-vue-next/es/style/index.css'
import '@/styles/index.less'

import App from './App.vue'

const config = {
  errorHandler:(err, instance, info) => {
    // 处理错误，例如：可以报告给服务端
  }
}

createApp(App)
  .use(store)
  .use(router)
  .use(directives)
  .use(MessagePlugin)
  .use(PhosphorIcons)
  .mount('#app')
