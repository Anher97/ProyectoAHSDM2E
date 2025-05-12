<template>
  <v-app-bar app color="primary" dark>
    <v-toolbar-title>CamionFlex</v-toolbar-title>

    <v-spacer></v-spacer>

    <div v-if="!isLoggedIn">
      <v-btn to="/login" text>Login</v-btn>
      <v-btn to="/crear-usuario" text>Crear Usuario</v-btn>
    </div>

    <div v-else class="d-flex align-center">
      <div class="mr-4">
        <div><strong>Bienvenido, {{ apodoUsuario }}</strong></div>
        <div><small>Rol: {{ rolUsuario }}</small></div>
      </div>
      <v-btn to="/usuarios" text>Usuarios</v-btn>
      <v-btn to="/camiones" text>Camiones</v-btn>
      <v-btn text @click="logout">Cerrar sesión</v-btn>
    </div>
  </v-app-bar>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  computed: {
    ...mapGetters(['isLoggedIn', 'apodoUsuario', 'rolUsuario']),
  },
  methods: {
    logout() {
      this.$store.dispatch('logout');
      this.$router.push('/logout');
    },
  },
};
</script>
