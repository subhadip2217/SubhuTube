import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Dev/preview servers bind to 0.0.0.0 and accept any host so the Arena
// live preview (and Vercel) can reach the app without a 403.
export default defineConfig({
  plugins: [react()],
  server: { host: '0.0.0.0', port: 5173, allowedHosts: true },
  preview: { host: '0.0.0.0', port: 4173, allowedHosts: true },
});
