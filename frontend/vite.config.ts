import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// 로컬 개발: 브라우저는 5173(Vite)으로만 요청하고, /api 요청은 Vite 가 8080(Spring Boot)으로 프록시한다.
// → 브라우저 입장에서 같은 출처(5173) 요청이므로 CORS 가 필요 없다.
// 운영(단일 서버 배포): `npm run build` 산출물이 backend/src/main/resources/static 으로 직접 출력되어
// 별도 복사 없이 8080 하나로 서빙된다.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: '../backend/src/main/resources/static',
    emptyOutDir: true,
    sourcemap: false,
  },
});
