<template>
  <v-container>
    <h1 class="mb-4">Camiones</h1>

    <!-- Spinner o mensaje de carga -->
    <v-progress-circular
        v-if="isLoading"
        indeterminate
        color="primary"
        class="my-5"
    ></v-progress-circular>

    <!-- Mensaje de error -->
    <v-alert
        v-if="errorMessage"
        type="error"
        dismissible
        class="mb-4"
    >
      {{ errorMessage }}
    </v-alert>

    <!-- Campo de búsqueda -->
    <v-row class="mb-4">
      <v-col cols="12" md="3">
        <v-select
            v-model="searchField"
            :items="searchFields"
            label="Buscar por"
            clearable
        ></v-select>
      </v-col>

      <v-col cols="12" md="9">
        <v-text-field
            v-model="search"
            label="Buscar"
            prepend-inner-icon="mdi-magnify"
            clearable
        ></v-text-field>
      </v-col>
    </v-row>

    <!-- Tabla de camiones -->
    <v-data-table
        :headers="headers"
        :items="filteredCamiones"
        :items-per-page="10"
        class="elevation-1"
        fixed-header
        density="comfortable"
        :sort-by.sync="sortBy"
        :sort-desc.sync="sortDesc"
    >
      <template v-slot:item.precioPorDia="{ item }">
        {{ item.precioPorDia }} €
      </template>

      <template v-slot:item.disponibilidad="{ item }">
        <v-icon color="green" v-if="item.disponibilidad">mdi-check</v-icon>
        <v-icon color="red" v-else>mdi-close</v-icon>
      </template>

      <template v-slot:item.acciones="{ item }">
        <v-btn
            color="info"
            size="small"
            @click="verDetalle(item)"
        >
          Ver Detalle
        </v-btn>
      </template>
    </v-data-table>
  </v-container>
</template>

<script>
import api from '../../http.js';

export default {
  data() {
    return {
      camiones: [],
      isLoading: false,
      errorMessage: '',
      search: '',
      searchField: 'marca',
      searchFields: ['marca', 'modelo', 'anio', 'descripcion'],
      sortBy: ['marca'],
      sortDesc: false,
      headers: [
        { title: 'Marca', key: 'marca', sortable: true },
        { title: 'Modelo', key: 'modelo', sortable: true },
        { title: 'Año', key: 'anio', sortable: true },
        { title: 'Precio/día', key: 'precioPorDia', sortable: true },
        { title: 'Disponibilidad', key: 'disponibilidad', sortable: false },
        { title: 'Descripción', key: 'descripcion', sortable: false },
        { title: 'Acciones', key: 'acciones', sortable: false },
      ],
    };
  },
  mounted() {
    this.cargarCamiones();
  },
  computed: {
    filteredCamiones() {
      if (!this.search) return this.camiones;

      return this.camiones.filter(camion => {
        const value = camion[this.searchField]
            ? camion[this.searchField].toString().toLowerCase()
            : '';
        return value.includes(this.search.toLowerCase());
      });
    },
  },
  methods: {
    cargarCamiones() {
      this.isLoading = true;
      this.errorMessage = '';
      api.get('/api/camiones')
          .then(response => {
            if (Array.isArray(response.data)) {
              this.camiones = response.data;
            } else {
              this.errorMessage = 'Los datos de los camiones no están en el formato esperado.';
            }
            this.isLoading = false;
          })
          .catch(error => {
            console.error('Error fetching camiones:', error);
            this.errorMessage = 'Hubo un error al cargar los camiones. Intenta nuevamente más tarde.';
            this.isLoading = false;
          });
    },

    verDetalle(camion) {
      this.$router.push({
        name: 'DetalleCamion',
        params: {
          marca: encodeURIComponent(camion.marca),
          modelo: encodeURIComponent(camion.modelo),
        },
      });
    },
  },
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

.v-data-table th,
.v-data-table td {
  border: 1px solid black !important;
  text-align: center;
}

/* Modo oscuro */
.v-theme--dark .v-data-table th,
.v-theme--dark .v-data-table td {
  border: 1px solid white !important;
  color: white !important;
}


</style>
