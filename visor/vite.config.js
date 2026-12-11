import { defineConfig } from 'vite'

export default defineConfig({
  // Panel de DevTools (solo mientras desarrollo)
  devtools: {
    apply: 'serve',
  },

  // Recepcionista: reenvía según cómo empieza la ruta
  server: {
    // Vigilar cambios preguntando cada rato (el aviso normal de macOS no le estaba llegando a Vite)
    watch: { usePolling: true, interval: 300 },
    proxy: {
      //'/dicom-web': 'http://localhost:8042', // Orthanc: metadatos y píxeles
      '/dicomweb': 'http://localhost:8080',  // mi backend: lista de cortes
    },
  },

  // Lo mismo que funcionó en la prueba para Cornerstone
  optimizeDeps: {
    exclude: ['@cornerstonejs/dicom-image-loader'],
    include: [
      'dicom-parser',
      '@cornerstonejs/codec-charls/decodewasmjs',
      '@cornerstonejs/codec-libjpeg-turbo-8bit/decodewasmjs',
      '@cornerstonejs/codec-libjxl/decodewasmjs',
      '@cornerstonejs/codec-openjpeg/decodewasmjs',
      '@cornerstonejs/codec-openjph/wasmjs',
    ],
  },
  worker: {
    format: 'es',
  },
})