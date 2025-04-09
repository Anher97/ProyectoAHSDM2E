// src/router/index.js
import {createRouter, createWebHistory} from 'vue-router';
import Usuario from '../views/Usuario.vue';
import Camion from '../views/Camion.vue';
import Login from "@/views/Login.vue";
import crearUsuario from "@/views/CrearUsuario.vue";

const routes = [
    {
        path: '/',
        component: Usuario,
        name: 'Usuarios'
    },
    {
        path: '/camiones',
        component: Camion,
        name: 'Camiones'
    },
    {
        path: '/login',
        component: Login,
        name: 'Login'
    },
    {
        path: '/crear-usuario',
        component: crearUsuario,
        name: 'CrearUsuario'
    }

];

const router = createRouter({
    history: createWebHistory(process.env.BASE_URL),
    routes
});

export default router;
