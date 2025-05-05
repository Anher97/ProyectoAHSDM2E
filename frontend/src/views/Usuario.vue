<template>
  <div>
    <h1>Usuarios</h1>
    <table>
      <thead>
      <tr>
        <th @click="ordenarPor('apodo')">Apodo</th>
        <th @click="ordenarPor('nombre')">Nombre</th>
        <th @click="ordenarPor('apellido')">Apellido</th>
        <th @click="ordenarPor('email')">Email</th>
        <th @click="ordenarPor('password')">Password</th>
        <th @click="ordenarPor('rol')">Rol</th>
        <th>Acciones</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="usuario in usuarios" :key="usuario.idUsuario">
        <td>{{ usuario.apodo }}</td>
        <td>{{ usuario.nombre }}</td>
        <td>{{ usuario.apellido }}</td>
        <td>{{ usuario.email }}</td>
        <td>{{ usuario.password }}</td>
        <td>{{ usuario.rol }}</td>
        <td>
          <button class="btn-borrar" v-if="!usuario.borrado" @click="borrarUsuario(usuario.idUsuario)">Borrar</button>
          <button class="btn-restaurar" v-if="usuario.borrado" @click="restaurarUsuario(usuario.idUsuario)">Restaurar</button>
        </td>
      </tr>
      </tbody>
    </table>
  </div>
</template>

<script>
import api from '../http';

export default {
  data() {
    return {
      usuarios: [],
      criterioOrden: null,
      direccionOrden: 1, // 1 = ascendente, -1 = descendente
    };
  },
  mounted() {
    this.cargarUsuarios();
  },
  methods: {
    cargarUsuarios() {
      api.get('/api/usuarios')
          .then(response => {
            this.usuarios = response.data;
          })
          .catch(error => {
            console.error('Error fetching usuarios:', error);
          });
    },
    borrarUsuario(id) {
      if (confirm('¿Estás seguro de que deseas borrar este usuario?')) {
        api.delete(`/api/usuarios/${id}`)
            .then(() => {
              // No se elimina de la tabla directamente; recargamos los usuarios
              this.cargarUsuarios();
            })
            .catch(error => {
              console.error('Error al borrar usuario:', error);
            });
      }
    },
    restaurarUsuario(id) {
      if (confirm('¿Estás seguro de que deseas restaurar este usuario?')) {
        api.put(`/api/usuarios/restaurar/${id}`)
            .then(() => {
              // Recargamos la lista completa de usuarios después de restaurar
              this.cargarUsuarios();
            })
            .catch(error => {
              console.error('Error al restaurar usuario:', error);
            });
      }
    },
    ordenarPor(criterio) {
      if (this.criterioOrden === criterio) {
        this.direccionOrden = -this.direccionOrden; // Cambiar dirección si ya se está ordenando por este criterio
      } else {
        this.criterioOrden = criterio;
        this.direccionOrden = 1; // Orden ascendente por defecto
      }
      this.usuarios.sort((a, b) => {
        if (a[criterio] < b[criterio]) return -1 * this.direccionOrden;
        if (a[criterio] > b[criterio]) return 1 * this.direccionOrden;
        return 0;
      });
    }
  }
};
</script>

<style scoped>
table {
  border-collapse: collapse;
  margin-top: 1rem;
  table-layout: auto; /* Permite que el ancho de las columnas se ajuste automáticamente */
  font: 12px sans-serif;
}

th, td {
  padding: 0.75rem;
  border: 1px solid #ccc;
  text-align: left;
  cursor: pointer;
}

th:hover {
  background-color: #f1f1f1;
}

button {
  color: white;
  border: none;
  padding: 0.4rem 0.8rem;
  cursor: pointer;
  border-radius: 4px;
}

button.btn-borrar {
  background-color: #e74c3c;
}

button.btn-restaurar {
  background-color: #2ecc71;
}

button.btn-borrar:hover {
  background-color: #c0392b;
}

button.btn-restaurar:hover {
  background-color: #27ae60;
}

/* Solución al problema de diseño de la página */
body {
  overflow-x: hidden; /* Evitar desplazamiento horizontal */
}

h1 {
  margin-bottom: 1rem;
}

table {
  margin-bottom: 2rem;
}

td, th {
  max-width: 200px; /* Limita el ancho máximo para evitar que las celdas se estiren demasiado */
  overflow: hidden;
  text-overflow: ellipsis; /* Añade "..." cuando el texto es demasiado largo para caber */
  white-space: nowrap; /* Evita que el texto se rompa en varias líneas */
}
</style>
