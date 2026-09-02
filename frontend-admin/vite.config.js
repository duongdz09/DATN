import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5174,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/thuGiayModelGeminiAI': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/anhGiayTheoThuongHieu': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/anhGiayColor': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/anh_giay_fill_san_pham': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/ai-results': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
