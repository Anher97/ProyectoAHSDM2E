import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from '@/store';  // Asegúrate de que la importación apunte correctamente a store/index.js

createApp(App)
    .use(router)
    .use(store)  // Aquí es donde agregamos Vuex
    .mount('#app');


