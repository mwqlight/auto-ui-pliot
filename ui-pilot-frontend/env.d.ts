/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_APP_TITLE: string
  readonly VITE_APP_VERSION: string
  readonly VITE_API_BASE_URL: string
  readonly VITE_WS_BASE_URL: string
  readonly VITE_OPENAI_API_KEY: string
  readonly VITE_AI_SERVICE_URL: string
  readonly VITE_ENABLE_AI_GENERATION: string
  readonly VITE_ENABLE_REAL_TIME_COLLABORATION: string
  readonly VITE_ENABLE_COMPONENT_MARKET: string
  readonly VITE_ENABLE_DEBUG: string
  readonly VITE_LOG_LEVEL: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}