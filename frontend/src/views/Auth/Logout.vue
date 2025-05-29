<template>
  <v-container class="d-flex justify-center align-center fill-height">
    <v-card elevation="6" max-width="500" class="pa-6">
      <v-card-title class="text-h6 font-weight-bold text-center">
        ¿Seguro que quieres cerrar sesión?
      </v-card-title>

      <v-card-text class="text-body-1 text-center">
        Estás a punto de cerrar sesión. Si lo haces, perderás el acceso hasta que te vuelvas a autenticar.
      </v-card-text>

      <v-card-actions class="justify-center mt-4">
        <v-btn color="error" variant="flat" @click="logout">
          Sí, quiero cerrar sesión
        </v-btn>
        <v-btn color="primary" variant="outlined" @click="cancel">
          Cancelar
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-container>
</template>

<script>
export default {
  name: "Logout",
  methods: {
    logout() {
      this.$store.dispatch("logout");
      setTimeout(() => {
        this.$router.push("/");
        alert("Has cerrado sesión con éxito.");
      }, 0);
    },
    cancel() {
      this.$router.push("/");
    },
  },
};
</script>

<style scoped>
.fill-height {
  height: 100vh;
}
</style>
