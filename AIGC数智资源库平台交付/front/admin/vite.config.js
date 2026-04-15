import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

import viteCompression from "vite-plugin-compression"

import Components from 'unplugin-vue-components/vite'
import { TDesignResolver } from '@tdesign-vue-next/auto-import-resolver'
import AutoImport from 'unplugin-auto-import/vite'
import svgLoader from 'vite-svg-loader'
import { viteMockServe } from 'vite-plugin-mock'

// https://vite.dev/config/
export default defineConfig(({ mode, command }) => {
  const env = loadEnv(mode, process.cwd())
  const { VITE_APP_ENV, VITE_APP_BASE_URL, VITE_APP_BASE_DIR } = env

  return {
    // 适用于createWebHashHistory的子目录形式，见/router/index.js
    // 如果是createWebHistory根目录可以注释下面这行代码
    base: VITE_APP_BASE_DIR,
    plugins: [
      vue(),
      svgLoader(),
      AutoImport({
        imports: ['vue', 'pinia', 'vue-router'],
        resolvers: [TDesignResolver({library: 'vue-next', resolveIcons: true})],
      }),
      Components({
        resolvers: [
          TDesignResolver({library: 'vue-next', resolveIcons: true}),
        ],
      }),
      viteCompression({
        verbose: true,
        disable: env.VITE_APP_ENV === 'production',
        deleteOriginFile: true,
        // filter: /\.(js|mjs|json|css|html|ttf)$/i,
        threshold: 1024,
        algorithm: "gzip",
        ext: ".gz", //文件类型
      }),
      // viteMockServe({
      //   mockPath: 'mock',
      //   localEnabled: true,
      //   logger: true,
      //   watchFiles: true,
      // })
    ],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, './src'),
      },
    },
    server: {
      // https://cn.vitejs.dev/config/#server-proxy
      proxy: {
        '^/api\\d*': {
          target: VITE_APP_BASE_URL,
          changeOrigin: true
        }
      }
    },
    // css: {
    //   preprocessorOptions: {
    //     less: {
    //       javascriptEnabled: true,
    //     }
    //   }
    // }
  }
})
