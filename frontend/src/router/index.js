// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router';
import ListaUsuarios from '../views/ListaUsuarios.vue';
import ListaCamiones from '../views/ListaCamiones.vue';
import Login from "@/views/Login.vue";
import crearUsuario from "@/views/CrearUsuario.vue";
import Home from "@/views/Home.vue";
import Logout from "@/views/Logout.vue";
import NotAuthorized from "@/views/NotAuthorized.vue";
import store from "@/store/index.js";

const routes = [
    {
        path: '/',
        component: Home,
        name: 'Home'
    },
    {
        path: '/usuarios',
        component: ListaUsuarios,
        name: 'Usuarios',
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR'] }  // Solo ADMIN puede acceder
    },
    {
        path: '/camiones',
        component: ListaCamiones,
        name: 'Camiones',
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR','EMPLEADO'] }
    },
    {
        path: '/ListaCamiones/:marca/:modelo',
        name: 'DetalleCamion',
        component: () => import('@/views/DetalleCamion.vue'),
    },
    {
        path: '/login',
        component: Login,
        name: 'Login'
    },
    {
        path: '/crear-usuario',
        component: crearUsuario,
        name: 'CrearUsuario',
    },
    {
        path: '/logout',
        component: Logout,
        name: 'Logout',
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR', 'CLIENTE', 'EMPLEADO'] }
    },
    {
        path: '/alquiler',
        name: 'CrearAlquiler',
        component: () => import('@/views/CrearAlquiler.vue'),
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR', 'CLIENTE', 'EMPLEADO'] }
    },
    {
        path: '/alquileres',
        name: 'Alquileres',
        component: () => import('@/views/ListaAlquileres.vue'),
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR', 'EMPLEADO'] }
    },
    {
        path: '/usuario',
        name: 'PerfilActual',
        component: () => import('@/views/PerfilUsuario.vue'),
        meta: { requiresAuth: true },
    },
    {
        path: '/usuario/:apodo',
        name: 'PerfilUsuarioAdmin',
        component: () => import('@/views/PerfilUsuario.vue'),
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR'] }
    },
    {
        path: '/valoracion',
        name: 'crearValoracion',
        component: () => import('@/views/crearValoracion.vue')
    },

    {
        path: '/not-authorized',
        component: NotAuthorized,
        name: 'NotAuthorized'
    }

];

const router = createRouter({
    history: createWebHistory(process.env.BASE_URL),
    routes
});

// Guarda global para verificar autenticación y autorización
router.beforeEach((to, from, next) => {
    const isLoggedIn = store.getters.isLoggedIn;  // Verifica si el usuario está logueado
    const userRole = store.getters.rolUsuario;  // Obtiene el rol del usuario desde Vuex

    // Si la ruta requiere autenticación y no está logueado
    if (to.meta.requiresAuth && !isLoggedIn) {
        return next({
            path: '/login',
            query: {redirected : 'true'} // Usamos query String
        });  // Redirige a login
    }

    // Si la ruta requiere un rol específico y el usuario no tiene ese rol
    if (to.meta.roles && !to.meta.roles.includes(userRole)) {
        return next('/not-authorized');  // Redirige a una página de "No autorizado" (deberías crearla)
    }

    next();  // Permite el acceso
});
export default router;
