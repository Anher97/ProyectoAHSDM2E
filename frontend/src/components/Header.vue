<template>
  <v-app-bar app color="primary" dark>
    <!-- Contenedor común: Imagen + Texto separados pero alineados -->
    <div class="d-flex align-center ml-4" @click="volverHome">
      <!-- Imagen en su propio div -->
      <div class="clickable-user-info">
        <v-img
            :src="logo"
            alt="Logo"
            height="60"
            width="60"
            class="user-logo mr-2"
        />
      </div>

      <!-- Texto separado, pero pegado -->
      <div v-if="isLoggedIn" class="user-text">
        <div><strong>Bienvenido, {{ apodoUsuario }}</strong></div>
        <div><small>Rol: {{ rolUsuario }}</small></div>
      </div>
    </div>

    <v-spacer></v-spacer>

    <div v-if="!isLoggedIn">
      <v-btn to="/login" text>Login</v-btn>
      <v-btn to="/crear-usuario" text>Crear Usuario</v-btn>
    </div>

    <div v-else class="d-flex align-center">
      <v-btn to="/usuarios" text>Usuarios</v-btn>
      <v-btn to="/camiones" text>Camiones</v-btn>
      <v-btn text @click="logout">Cerrar sesión</v-btn>
    </div>
  </v-app-bar>
</template>

<script>
import { mapGetters } from 'vuex';
import logo from '../assets/logo.png';

export default {
  computed: {
    ...mapGetters(['isLoggedIn', 'apodoUsuario', 'rolUsuario']),
  },
  methods: {
    logout() {
      this.$store.dispatch('logout');
      this.$router.push('/logout');
    },
    volverHome() {
      // Usar directamente this.$router.push para navegar a la raíz
      this.$router.push('/');
    },
  },
  data() {
    return {
      logo,
    };
  }
};
</script>

<style scoped>
.user-logo {
  border-radius: 50%;
  object-fit: cover;
}

.clickable-user-info {
  cursor: pointer;
}

.user-text {
  white-space: nowrap; /* Evita que el texto se divida en múltiples líneas */
}
</style>


