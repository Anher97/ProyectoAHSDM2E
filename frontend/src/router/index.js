// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router';
import ListaUsuarios from '../views/Usuarios/ListaUsuarios.vue';
import ListaCamiones from '../views/Camiones/ListaCamiones.vue';
import Login from "@/views/Auth/Login.vue";
import crearUsuario from "@/views/Usuarios/CrearUsuario.vue";
import Home from "@/views/Home.vue";
import Logout from "@/views/Auth/Logout.vue";
import NotAuthorized from "@/views/Auth/NotAuthorized.vue";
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
        component: () => import('@/views/Camiones/DetalleCamion.vue'),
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
        component: () => import('@/views/Alquileres/CrearAlquiler.vue'),
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR', 'CLIENTE', 'EMPLEADO'] }
    },
    {
        path: '/alquileres',
        name: 'Alquileres',
        component: () => import('@/views/Alquileres/ListaAlquileres.vue'),
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR', 'EMPLEADO'] }
    },
    {
        path: '/usuario',
        name: 'PerfilActual',
        component: () => import('@/views/Usuarios/PerfilUsuario.vue'),
        meta: { requiresAuth: true },
    },
    {
        path: '/usuario/:apodo',
        name: 'PerfilUsuarioAdmin',
        component: () => import('@/views/Usuarios/PerfilUsuario.vue'),
        meta: { requiresAuth: true, roles: ['ADMINISTRADOR'] }
    },
    {
        path: '/valoracion',
        name: 'crearValoracion',
        component: () => import('@/views/Valoraciones/CrearValoracion.vue')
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
