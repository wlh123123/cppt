import { createApp } from 'vue'
import store from '@/store'
import directives from '@/directive'
import router from '@/router'
import '@/router/permission'

import PhosphorIcons from "@phosphor-icons/vue"

import App from './App.vue'
import './theme.less'

createApp(App)
  .use(store)
  .use(router)
  .use(directives)
  .use(PhosphorIcons)
  .mount('#app')
