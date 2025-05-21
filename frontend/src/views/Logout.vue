<template>
  <div class="logout-container">
    <h2>¿Seguro que quieres cerrar sesión?</h2>
    <p>Estás a punto de cerrar sesión, si lo haces, perderás el acceso hasta que te vuelvas a autenticar.</p>

    <div class="button-container">
      <button @click="logout" class="btn-confirm">Sí, quiero cerrar sesión</button>
      <button @click="cancel" class="btn-cancel">Cancelar</button>
    </div>

  </div>
</template>

<script>
export default {
  name: "Logout",
  data() {
    return {
      logoutSuccess: false,  // Para mostrar el pop-up de confirmación
    };
  },
  methods: {
    logout() {
      // Llamamos al logout de Vuex
      this.$store.dispatch('logout');

      // Redirigimos a la página principal después de un breve retraso para que la sesión se cierre correctamente
      setTimeout(() => {
        this.$router.push('/'); // O redirige a la página de inicio según lo que prefieras
        alert('Has cerrado sesión con éxito.');
      }, 0); // Ajusta el tiempo si es necesario
    },
    cancel() {
      // Si el usuario cancela, redirigimos a la página principal
      this.$router.push('/');
    }
  }
};
</script>

<style scoped>
.logout-container {
  max-width: 400px;
  margin: auto;
  text-align: center;
  padding: 2rem;
}

.button-container {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-top: 20px;
}

button {
  padding: 0.5rem 1rem;
  border: none;
  background-color: #4CAF50;
  color: white;
  cursor: pointer;
  font-size: 1rem;
}

button:hover {
  background-color: #45a049;
}

.btn-cancel {
  background-color: #f44336;
}

.btn-cancel:hover {
  background-color: #e53935;
}

/* Estilo del popup de éxito */
.popup {
  margin-top: 20px;
  background-color: #f0f0f0;
  padding: 20px;
  border-radius: 5px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.popup button {
  background-color: #008CBA;
  border-radius: 5px;
}

.popup button:hover {
  background-color: #006f8b;
}
</style>
