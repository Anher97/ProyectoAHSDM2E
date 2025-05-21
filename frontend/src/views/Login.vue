<template>
  <v-container fluid>
    <v-row justify="center">
      <v-col cols="12" sm="8" md="4">
        <v-card class="pa-4">
          <v-card-title class="text-center text-h5">Iniciar sesión</v-card-title>

          <!-- Añado una clase personalizada para el padding -->
          <v-alert
              v-if="wasRedirected"
              type="error"
              text="Debes iniciar sesión para poder acceder a este recurso."
              class="custom-alert"
          >
          </v-alert>

          <v-form @submit.prevent="login" v-model="valid">
            <v-text-field
                v-model="apodo"
                label="Nombre de usuario"
                outlined
                dense
                required
            />
            <v-text-field
                v-model="password"
                label="Contraseña"
                type="password"
                outlined
                dense
                required
            />
            <v-btn :disabled="!valid" color="primary" type="submit" block>Iniciar sesión</v-btn>
          </v-form>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script>
import axios from 'axios';
import { jwtDecode } from 'jwt-decode';

export default {
  data() {
    return {
      apodo: '',
      password: '',
      valid: false, // Controla la validez del formulario
    };
  },
  computed: {
    wasRedirected() {
      return this.$route.query.redirected === 'true';
    }
  },
  methods: {
    async login() {
      try {
        const response = await axios.post('http://localhost:8080/api/auth/login', {
          username: this.apodo,
          password: this.password,
        });

        if (response.status === 200) {
          const { token } = response.data;
          const decoded = jwtDecode(token);
          const { apodo, rol } = decoded;

          this.$store.dispatch('login', { apodo, rol, token });

          this.$router.push('/');
        } else {
          alert('Login failed: Usuario o contraseña incorrectos');
        }
        if (response.status === 410){
          alert('Login failed: Usuario o contraseña incorrectos');
        }
      } catch (error) {
        console.error('Login failed:', error);
        // Aquí capturamos el mensaje de error del backend
        const errorMessage = error.response ? error.response.data.message : error.message;
        alert('Login failed: ' + errorMessage);
      }
    }
  }
};
</script>

<style scoped>
/* Añadir padding a v-alert */
.custom-alert {
margin: 10px;
}
</style>
