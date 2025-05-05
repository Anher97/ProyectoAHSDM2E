<template>
  <header>
    <div class="header-content">
      <nav v-if="!isLoggedIn">
        <ul>
          <li><router-link to="/login">Login</router-link></li>
          <li><router-link to="/crear-usuario">Crear Usuario</router-link></li>
        </ul>
      </nav>

      <nav v-else>
        <p><strong>¡Bienvenido! {{ apodoUsuario }}</strong></p>
        <p><strong>Rol: {{ rolUsuario }}</strong></p>
        <ul>
          <li><router-link to="/usuarios">Usuarios</router-link></li>
          <li><router-link to="/camiones">Camiones</router-link></li>
          <li><a href="#" @click.prevent="logout">Cerrar sesión</a></li>
        </ul>
      </nav>
    </div>
  </header>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  name: 'Header',

  computed: {
    ...mapGetters(['isLoggedIn', 'apodoUsuario', 'rolUsuario']),
  },

  methods: {
    logout() {
      this.$store.dispatch('logout'); // Llama a la acción de logout en Vuex
      this.$router.push('/logout');  // Redirige a la vista de logout para mostrar confirmación
    },
  },
};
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
