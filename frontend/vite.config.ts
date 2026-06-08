import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://k13a109.p.ssafy.io',
        changeOrigin: true,
        secure: false,
      },
      '/chatgpt': {
        target: 'http://k13a109.p.ssafy.io:8080',
        changeOrigin: true,
        secure: false,
      },
    },
  },
})
