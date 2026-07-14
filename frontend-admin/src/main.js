import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './style.css'
import { formatPrice, formatDateTime } from './utils/format'

const app = createApp(App)
app.use(createPinia())
app.use(router)

app.config.globalProperties.$formatPrice = formatPrice
app.config.globalProperties.$formatDateTime = formatDateTime

app.mount('#app')
