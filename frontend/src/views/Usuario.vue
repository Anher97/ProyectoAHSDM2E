<!-- src/views/Usuario.vue -->
<template>
  <div>
    <h1>Usuarios</h1>
    <ul>
      <li v-for="usuario in usuarios" :key="usuario.idUsuario">
        {{ usuario.apodo}} - {{ usuario.nombre }} - {{ usuario.apellido }}- {{ usuario.email }} - {{ usuario.password }} - {{ usuario.rol }}
      </li>
    </ul>
  </div>
</template>

<script>
import api from '../http';

export default {
  data() {
    return {
      usuarios: []
    };
  },
  mounted() {
    api.get('/api/usuarios')  // Suponiendo que tienes un endpoint que devuelve todos los usuarios
        .then(response => {
          this.usuarios = response.data;
        })
        .catch(error => {
          console.error('Error fetching usuarios:', error);
        });
  }
};
</script>
