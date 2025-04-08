<template>
  <div class="login-container">
    <h2>Login</h2>
    <form @submit.prevent="login">
      <div>
        <label for="apodo">Username:</label>
        <input type="apodo" id="apodo" v-model="apodo" required />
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
        const response = await this.$http.post('http://localhost:8080/api/login', {
          username: this.apodo,
          password: this.password
        });
        // Si la autenticación es exitosa, guarda el token en el almacenamiento local
        localStorage.setItem('authToken', response.data.token);
        console.log('Token:', response.data.token);
        this.$router.push('/');  // Redirige a la página principal después de loguearse
      } catch (error) {
        alert('Login failed: ' + error.response.data.message);
      }
    }
  }
};
</script>
