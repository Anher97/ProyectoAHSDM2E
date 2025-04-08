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

export default {
  data() {
    return {
      apodo: '',
      password: '',
    };
  },
  methods: {
    async login() {
      try {
        // Enviar las credenciales al backend
        const response = await axios.post('http://localhost:8080/api/login', {
          username: this.apodo,
          password: this.password
        }, { withCredentials: true });

        // Si la autenticación es exitosa, redirige al usuario
        console.log(response); // Esto te ayudará a verificar la respuesta
        this.$router.push('/');  // Redirige a la página principal o alguna otra vista

      } catch (error) {
        console.error('Login failed:', error); // Manejo de errores
        alert('Login failed: ' + (error.response ? error.response.data.message : error.message));
      }
    }
  }
};
</script>
