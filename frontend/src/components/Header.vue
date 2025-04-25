<template>
  <header>
    <div class="header-content">
      <nav v-if="!isLoggedIn">
        <ul>
          <li>
            <router-link to="/login">Login</router-link>
          </li>
          <li>
            <router-link to="/crear-usuario">Crear Usuario</router-link>
          </li>
        </ul>
      </nav>
      <nav v-if="isLoggedIn">
        <p><strong>¡Bienvenido! {{ apodoUsuario }} </strong></p>
        <p><strong>Rol: {{ rolUsuario }}</strong></p>
        <ul>
          <li>
            <router-link to="/usuarios">Usuarios</router-link>
          </li>
          <li>
            <router-link to="/camiones">Camiones</router-link>
          </li>
          <li>
            <router-link to="/logout">Cerrar sesión</router-link>
          </li>
        </ul>
      </nav>
    </div>
  </header>
</template>

<script>

import {mapGetters} from 'vuex';
import axios from "axios";

export default {
  name: 'Header',

  mounted() {
    this.fetchDetallesUsuario();
  },

  methods: {
    async fetchDetallesUsuario() {
      try {
        const response = await axios.get('/api/usuarios/detalles'); // Llamada al endpoint en Spring Boot
        const { apodo, rol } = response.data;

        this.$store.commit('setDetallesUsuario', { apodo: apodo, rol: rol });
      } catch (error) {
        console.error('Error fetching user details:', error);
      }
    },
  },

  computed: {
    ...mapGetters(['isLoggedIn', 'apodoUsuario', 'rolUsuario']),
  },
}
</script>

<style scoped>
header {
  background-color: #f0f0f0;
  padding: 10px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

h1 {
  margin: 0;
}

nav ul {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
}

nav ul li {
  margin: 0 10px;
}
</style>
