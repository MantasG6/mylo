import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  // The backend has no CORS config, so the dev server proxies /api to it.
  server: { proxy: { '/api': 'http://localhost:8080' } },
  // Spring Boot serves the build from the jar's static/ folder.
  build: { outDir: '../target/classes/static', emptyOutDir: true },
})
