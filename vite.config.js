
import { defineConfig } from "vite";
import { resolve } from "node:path";
import { fileURLToPath } from "node:url";

const projectRoot = fileURLToPath(new URL(".", import.meta.url));

export default defineConfig({
  root: resolve(projectRoot, "frontend"),

  server: {
    port: 5173,
    proxy: {
      "/api": {
        target: "http://localhost:8000",
        changeOrigin: true,
      },
    },
  },

  build: {
    outDir: resolve(projectRoot, "dist"),
    emptyOutDir: true,

    rollupOptions: {
      input: {
        index: resolve(projectRoot, "frontend/index.html"),
        analyze: resolve(projectRoot, "frontend/analyze.html"),
        history: resolve(projectRoot, "frontend/history.html"),
        about: resolve(projectRoot, "frontend/about.html"),
        technology: resolve(projectRoot, "frontend/technology.html"),
        privacy: resolve(projectRoot, "frontend/privacy.html"),
      },
    },
  },
});
