// src/store.js
import { createStore } from 'vuex';
import {jwtDecode} from 'jwt-decode';

export default createStore({
    state: {
        token: localStorage.getItem('token') || null,
        apodo: null,
        rol: null,
    },
    mutations: {
        SET_USER(state, { apodo, rol, token }) {
            state.apodo = apodo;
            state.rol = rol;
            state.token = token;
        },
        LOGOUT(state) {
            state.apodo = null;
            state.rol = null;
            state.token = null;
        },
    },
    actions: {
        login({ commit }, { apodo, rol, token }) {
            commit('SET_USER', { apodo, rol, token });
            localStorage.setItem('token', token);
        },
        logout({ commit }) {
            commit('LOGOUT');
            localStorage.removeItem('token');
        },
        checkSession({ commit }) {
            const token = localStorage.getItem('token');
            if (token) {
                try {
                    const decoded = jwtDecode(token);
                    const { apodo, rol } = decoded;
                    commit('SET_USER', { apodo, rol, token });
                } catch (error) {
                    console.error('Token inválido:', error);
                    commit('LOGOUT');
                }
            }
        }
    },
    getters: {
        isLoggedIn: state => !!state.token,
        apodoUsuario: state => state.apodo,
        rolUsuario: state => state.rol,
        getToken: state => state.token,
    }
});
