import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// En desarrollo (npm run dev) Vite reenvía /api/* a los backends locales,
// igual que lo hace nginx dentro de Docker.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api/auth': {
        target: 'http://localhost:8081',
        rewrite: (path) => path.replace(/^\/api\/auth/, '/auth'),
      },
      '/api/eps': {
        target: 'http://localhost:8082',
        rewrite: (path) => path.replace(/^\/api\/eps/, ''),
      },
    },
  },
})
