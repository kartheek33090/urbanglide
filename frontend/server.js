
import express from 'express';
import { createProxyMiddleware } from 'http-proxy-middleware';
import path from 'path';
import { fileURLToPath } from 'url';

const app = express();
const PORT = 5173;

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

// Forward frontend API requests to Spring Boot API Gateway.
// /api/auth-service/... becomes /auth-service/...
app.use(
  '/api',
  createProxyMiddleware({
    target: 'http://127.0.0.1:8000',
    changeOrigin: true,
    pathRewrite: {
      '^/api': ''
    }
  })
);

// Serve the production React build.
app.use(express.static(path.join(__dirname, 'dist')));

// Support React client-side routes.
app.use((req, res) => {
  res.sendFile(path.join(__dirname, 'dist', 'index.html'));
});
app.listen(PORT, '0.0.0.0', () => {
  console.log(`UrbanGlide production server running at http://localhost:${PORT}`);
});
