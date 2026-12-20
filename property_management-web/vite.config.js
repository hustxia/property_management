import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 9041,
    proxy: {
      '/dev-api': {
        target: 'http://127.0.0.1:8141',
        changeOrigin: true,
        rewrite: (p) => p.replace(/^\/dev-api(\/api\/demo)?/, '')
      },
      // 静态素材（后端 resources/static/img），漏配会整页显示占位图
      '/img': {
        target: 'http://127.0.0.1:8141',
        changeOrigin: true
      }
    }
  }
})
