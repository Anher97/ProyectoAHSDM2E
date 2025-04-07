import { createApp } from 'vue';
import App from './App.vue';
import router from './router';

// Polyfill process.env
import 'process/browser';

createApp(App)
    .use(router)
    .mount('#app');
