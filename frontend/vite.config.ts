import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    // Sends API calls to the management service, so the browser sees one address and needs no CORS setup
    proxy: { '/api': 'http://localhost:8080' },
  },
})
