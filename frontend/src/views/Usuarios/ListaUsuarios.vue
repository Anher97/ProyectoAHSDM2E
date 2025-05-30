<template>
  <v-container>
    <h1 class="mb-4">Usuarios</h1>

    <!-- Spinner o mensaje de carga -->
    <v-progress-circular v-if="isLoading" indeterminate color="primary"></v-progress-circular>

    <!-- Mensaje de error si no se pueden cargar los usuarios -->
    <v-alert v-if="errorMessage" type="error" dismissible>
      {{ errorMessage }}
    </v-alert>

    <!-- Campo de búsqueda -->
    <v-row>
      <v-col cols="12" md="3">
        <v-select
            v-model="searchField"
            :items="searchFields"
            label="Buscar por"
            class="mb-4"
        ></v-select>
      </v-col>

      <v-col cols="12" md="9">
        <v-text-field
            v-model="search"
            label="Buscar"
            class="mb-4"
            prepend-inner-icon="mdi-magnify"
            clearable
        ></v-text-field>
      </v-col>
    </v-row>

    <!-- Tabla de usuarios -->
    <v-data-table
        :items="filteredUsuarios"
        :headers="headers"
        :items-per-page="10"
        :sort-by.sync="criterioOrden"
        :sort-desc.sync="esDescendente"
        class="elevation-1"
        fixed-header
        density="comfortable"
    >
      <!-- Slot para las acciones personalizadas -->
      <template v-slot:item.perfil="{ item }">
        <v-btn
            color="info"
            size="small"
            @click="irPerfil(item.apodo)"
        >
          Ver Perfil
        </v-btn>
      </template>

      <template v-slot:item.acciones="{ item }">
        <v-btn
            v-if="!item.borrado"
            color="error"
            @click="borrarUsuario(item.idUsuario)"
            size="small"
        >
          Borrar
        </v-btn>
        <v-btn
            v-if="item.borrado"
            color="success"
            @click="restaurarUsuario(item.idUsuario)"
            size="small"
        >
          Restaurar
        </v-btn>
      </template>
    </v-data-table>
  </v-container>
</template>

<script>
import api from '../../http.js';
import {createRouter as $router} from "vue-router";

export default {
  data() {
    return {
      search: '',
      searchField: 'apodo', // Campo de búsqueda seleccionado por defecto
      searchFields: ['apodo', 'nombre', 'rol'], // Opciones de búsqueda
      usuarios: [],
      isLoading: true,
      errorMessage: '',
      criterioOrden: ['nombre'],
      esDescendente: false,
      headers: [
        { title: 'Apodo', key: 'apodo', sortable: true },
        { title: 'Nombre', key: 'nombre', sortable: true },
        { title: 'Apellido', key: 'apellido', sortable: true },
        { title: 'Email', key: 'email', sortable: true },
        { title: 'Teléfono', key: 'telefono', sortable: true },
        // { title: 'Contraseña', key: 'password', sortable: true },
        { title: 'Rol', key: 'rol', sortable: true },
        { title: 'Perfil', key: 'perfil', sortable: false },
        { title: 'Acciones', key: 'acciones', sortable: false },
      ]
    };
  },
  mounted() {
    this.cargarUsuarios();
  },
  computed: {
    // Computed property para filtrar los usuarios según el campo seleccionado
    filteredUsuarios() {
      if (!this.search) return this.usuarios; // Si no hay búsqueda, mostrar todos los usuarios

      return this.usuarios.filter(user => {
        const value = user[this.searchField] ? user[this.searchField].toString().toLowerCase() : '';
        return value.includes(this.search.toLowerCase()); // Compara con el valor en minúsculas
      });
    }
  },
  methods: {
    irPerfil(apodo) {
      this.$router.push(`/usuario/${apodo}`);
    },
    cargarUsuarios() {
      this.isLoading = true;
      this.errorMessage = '';
      api.get('/api/usuarios/all')
          .then(response => {
            if (Array.isArray(response.data)) {
              this.usuarios = response.data;
            } else {
              this.errorMessage = 'Los datos de los usuarios no están en el formato esperado.';
            }
            this.isLoading = false;
          })
          .catch(error => {
            console.error('Error fetching usuarios:', error);
            this.isLoading = false;
            this.errorMessage = 'Hubo un error al cargar los usuarios. Intenta nuevamente más tarde.';
          });
    },

    borrarUsuario(id) {
      if (confirm('¿Estás seguro de que deseas borrar este usuario?')) {
        api.delete(`/api/usuarios/${id}`)
            .then(() => {
              this.cargarUsuarios();
            })
            .catch(error => {
              console.error('Error al borrar usuario:', error);
              this.errorMessage = 'Error al borrar el usuario. Intenta nuevamente más tarde.';
            });
      }
    },

    restaurarUsuario(id) {
      if (confirm('¿Estás seguro de que deseas restaurar este usuario?')) {
        api.put(`/api/usuarios/restaurar/${id}`)
            .then(() => {
              this.cargarUsuarios();
            })
            .catch(error => {
              console.error('Error al restaurar usuario:', error);
              this.errorMessage = 'Error al restaurar el usuario. Intenta nuevamente más tarde.';
            });
      }
    }
  }
};
</script>

<style>
.v-data-table__th {
  background-color: #1976d2 !important;
  color: white !important;
  font-weight: bold;
  font-size: 16px;
  text-transform: uppercase;
  text-align: center;
  border: 1px solid black;
}

</style>
