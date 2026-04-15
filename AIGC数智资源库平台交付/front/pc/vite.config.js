import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { AntDesignVueResolver } from 'unplugin-vue-components/resolvers'
import AutoImport from 'unplugin-auto-import/vite'
import { viteMockServe } from 'vite-plugin-mock'
import path from 'path'

// https://vite.dev/config/
export default defineConfig(({ command, mode, isSsrBuild, isPreview }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const { VITE_APP_BASE_URL } = env

  return {
    // 插件
    plugins: [
      vue(),
      AutoImport({
        imports: ['vue', 'vue-router', 'pinia', '@vueuse/core']
      }),
      Components({
        resolvers: [
          AntDesignVueResolver({
            importStyle: 'less',
            resolveIcons: true,
          }),
          // (componentName) => {
          //   if (componentName.startsWith('Ph')) {
          //     return { name: componentName, from: '@phosphor-icons/vue' }
          //   }
          // }
        ]
      }),
      viteMockServe({
        mockPath: 'mock',
        // enable: false,
        // localEnabled: true,//command === 'dev',
        // prodEnabled: false,
        logger: true,
        watchFiles: true,
      })
    ],
    resolve: {
      alias: {
        '~': path.resolve(__dirname, './'),
        '@': path.resolve(__dirname, './src')
      },
      extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json', '.vue']
    },

    // 服务器选项
    server: {
      proxy: {
        '^/api\\d*': {
          target: VITE_APP_BASE_URL,
          changeOrigin: true
        }
      }
    },
  }
})
