import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Dev proxy: the frontend calls /api/... and Vite forwards it to the
// Spring Boot backend on :8080, so no CORS setup is needed in dev.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
