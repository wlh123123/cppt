import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import PhosphorIcons from "@phosphor-icons/vue"

// #ifdef H5
import quill from 'quill'
window.Quill = quill
// #endif

import App from './App'

export function createApp() {
  const app = createSSRApp(App)
  app.use(createPinia())
  app.use(PhosphorIcons)
  return {
    app
  }
}
