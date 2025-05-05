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
import {jwtDecode} from 'jwt-decode'; // ✅ IMPORTACIÓN CORRECTA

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
        const response = await axios.post('http://localhost:8080/api/auth/login', {
          username: this.apodo,
          password: this.password,
        });

        if (response.status === 200) {
          const { token } = response.data;

          // ✅ DECODIFICAMOS EL TOKEN PARA EXTRAER APODO Y ROL
          const decoded = jwtDecode(token);
          const { apodo, rol } = decoded;

          // ✅ GUARDAMOS TODO EN EL STORE
          this.$store.dispatch('login', { apodo, rol, token });

          // ✅ REDIRIGIMOS
          this.$router.push('/');
        } else {
          alert('Login failed: Usuario o contraseña incorrectos');
        }
      } catch (error) {
        console.error('Login failed:', error);
        alert('Login failed: ' + (error.response ? error.response.data.message : error.message));
      }
    }
  },
};
</script>

<style scoped>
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
