// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router';
import Usuario from '../views/Usuario.vue';
import Camion from '../views/Camion.vue';
import Valoracion from '../views/Valoracion.vue';

const routes = [
    { path: '/', component: Usuario },
    { path: '/camiones', component: Camion },
    { path: '/valoraciones', component: Valoracion }
];

const router = createRouter({
    history: createWebHistory(process.env.BASE_URL),
    routes
});

export default router;
