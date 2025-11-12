import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // set base from environment when building for GitHub Pages (e.g. '/repo-name/')
  base: process.env.VITE_BASE || '/',
})
