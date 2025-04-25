// src/store/index.js
import { createStore } from 'vuex';

const store = createStore({
    state: {
        isLoggedIn: false
    },
    mutations: {
        setLoggedIn(state, value) {
            state.isLoggedIn = value;
        }
    },
    actions: {
        async checkSession({ commit }) {
            const hasSession = document.cookie.split(';').some(cookie => cookie.trim().startsWith('JSESSIONID='));
            commit('setLoggedIn', hasSession);
        },
        login({ commit }) {
            commit('setLoggedIn', true); // Asumir que el login fue exitoso
        },
        logout({ commit }) {
            // Llamar al backend para hacer logout (si es necesario)
            fetch('http://localhost:8080/logout', {
                method: 'POST',
                credentials: 'include' // Para enviar cookies, si es necesario
            })
                .then(() => {
                    // Eliminar la cookie JSESSIONID manualmente
                    document.cookie = 'JSESSIONID=; Max-Age=0; path=/';  // Ajusta el 'path' si es necesario

                    // Restablecer el estado de autenticación
                    commit('setLoggedIn', false);

                    // Redirigir a la página principal
                    this.$router.push('/');
                })
                .catch((error) => {
                    console.error('Error al hacer logout:', error);
                });
        }

    },
    getters: {
        isLoggedIn: state => state.isLoggedIn
    }
});

export default store;
