// main.js
import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from '@/store';

// 👇 Importar Vuetify
import 'vuetify/styles'; // Muy importante
import vuetify from './plugins/vuetify'; // Asegúrate de importar correctamente el archivo vuetify.js

// Importar Material Design Icons
import '@mdi/font/css/materialdesignicons.css';

// Crear la aplicación Vue
createApp(App)
    .use(router)
    .use(store)
    .use(vuetify)  // Usar Vuetify configurado en plugins
    .mount('#app');
