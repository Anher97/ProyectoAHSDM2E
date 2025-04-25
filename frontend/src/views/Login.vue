<template>
  <div class="login-container">
    <h2>Login</h2>
    <form @submit.prevent="login">
      <div>
        <label for="apodo">Username:</label>
        <input type="text" id="apodo" v-model="apodo" required />
      </div>
      <div>
        <label for="password">Password:</label>
        <input type="password" id="password" v-model="password" required />
      </div>
      <button type="submit">Login</button>
    </form>
  </div>
</template>

<script>
import axios from 'axios';
import { mapActions } from 'vuex';

export default {
  data() {
    return {
      apodo: '',
      password: '',
    };
  },
  methods: {
    ...mapActions(['login']), // Llamar a la acción login desde Vuex

    async login() {
      try {
        // Enviar las credenciales al backend
        const response = await axios.post('http://localhost:8080/api/login', {
          username: this.apodo,
          password: this.password,
        }, { withCredentials: true });

        // Si la autenticación es exitosa, actualizar el estado en Vuex
        if (response.status === 200) {
          // Aquí es donde se envían los datos del usuario después de un login exitoso
          this.$store.dispatch('login', {
            apodo: this.apodo,  // Pasa el apodo de usuario
            rol: response.data.rol,  // Aquí se asume que el backend devuelve el rol
          });

          this.$router.push('/');  // Redirige a la página principal o alguna otra vista
        }
      } catch (error) {
        console.error('Login failed:', error); // Manejo de errores
        alert('Login failed: ' + (error.response ? error.response.data.message : error.message));
      }
    }
  }
};
</script>

<style scoped>
/* Estilos del formulario de login */
.login-container {
  width: 300px;
  margin: auto;
  padding: 20px;
}
input {
  width: 100%;
  margin: 10px 0;
}
button {
  width: 100%;
}
</style>
