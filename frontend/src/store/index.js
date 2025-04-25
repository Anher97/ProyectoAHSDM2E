import { createStore } from 'vuex';
import axios from "axios";

const store = createStore({
    state: {
        isLoggedIn: false,
        apodoUsuario: null,
        rolUsuario: null,
    },
    mutations: {
        setDetallesUsuario(state, { apodo, rol }) {
            state.apodoUsuario = apodo;
            state.rolUsuario = rol;
            state.isLoggedIn = true;
        },
        logout(state) {
            state.isLoggedIn = false;
            state.apodoUsuario = null;
            state.rolUsuario = null;
        },
        setLoggedIn(state, value) {
            state.isLoggedIn = value;
        },
    },
    actions: {
        // Definimos la acción login
        async login({ commit }, { apodo, rol }) {
            try {
                // Se simula una llamada a la API para autenticar al usuario
                // Esto lo puedes reemplazar con una solicitud real si es necesario
                commit('setDetallesUsuario', { apodo, rol });
                commit('setLoggedIn', true);
            } catch (error) {
                console.error('Error en el login:', error);
            }
        },

        async logout({ commit }) {
            try {
                // Llamar al backend para hacer logout (si es necesario)
                await fetch('http://localhost:8080/logout', {
                    method: 'POST',
                    credentials: 'include', // Para enviar cookies, si es necesario
                });

                // Restablecer el estado de Vuex después de logout
                commit('logout');
                this.$router.push('/');
            } catch (error) {
                console.error('Error al hacer logout:', error);
            }
        },

        async checkSession({ commit }) {
            try {
                const response = await axios.get('http://localhost:8080/check-session', {
                    withCredentials: true, // Asegúrate de que las cookies se envíen
                });

                // Verificamos si el backend indica que el usuario está logueado
                if (response.data.isLoggedIn) {
                    commit('setLoggedIn', true);
                    commit('setDetallesUsuario', {
                        apodo: response.data.apodo,
                        rol: response.data.rol,
                    });
                } else {
                    commit('setLoggedIn', false);
                }
            } catch (error) {
                console.error('Error al verificar la sesión:', error);
            }
        },
    },
    getters: {
        apodoUsuario: state => state.apodoUsuario,
        rolUsuario: state => state.rolUsuario,
        isLoggedIn: state => state.isLoggedIn,
    },
});

export default store;
