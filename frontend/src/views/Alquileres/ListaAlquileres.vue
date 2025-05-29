<template>
  <v-container>
    <h1 class="mb-4">Alquileres</h1>

    <v-progress-circular v-if="isLoading" indeterminate color="primary"/>
    <v-alert v-if="errorMessage" type="error" dismissible>
      {{ errorMessage }}
    </v-alert>

    <v-row>
      <v-col cols="12" md="3">
        <v-select
            v-model="searchField"
            :items="searchFields"
            label="Buscar por"
            class="mb-4"
        />
      </v-col>
      <v-col cols="12" md="9">
        <v-text-field
            v-model="search"
            label="Buscar"
            prepend-inner-icon="mdi-magnify"
            clearable
            class="mb-4"
        />
      </v-col>
    </v-row>

    <v-data-table
        :items="filteredAlquileres"
        :headers="headers"
        :items-per-page="10"
        :sort-by.sync="criterioOrden"
        :sort-desc.sync="esDescendente"
        class="elevation-1"
        fixed-header
        density="comfortable"
    >
      <!-- Slot para la columna estado con select HTML simple -->
      <template v-slot:item.estado="{ item }">
        <select
            v-model="item.estado"
            @change="cambiarEstado(item.idAlquiler, item.estado)"
            :style="{
      backgroundColor: estadoColor(item.estado),
      color: 'white',
      padding: '4px 8px',
      borderRadius: '4px',
      border: 'none'
    }"
        >
          <option
              v-for="estado in estadosDisponibles"
              :key="estado"
              :value="estado"
              :style="{
        backgroundColor: estadoColor(estado),
        color: 'white',
        fontWeight: 'bold',
        padding: '4px'
      }"
          >
            {{ estado }}
          </option>
        </select>
      </template>

    </v-data-table>
  </v-container>
</template>

<script>
import api from '../../http.js';

export default {
  data() {
    return {
      search: '',
      searchField: 'nombreCompleto',
      searchFields: ['nombreCompleto', 'apodo', 'modeloCamion', 'estado'],
      alquileres: [],
      isLoading: true,
      errorMessage: '',
      criterioOrden: ['fechaInicio'],
      esDescendente: false,
      estadosDisponibles: ['PENDIENTE', 'CONFIRMADO', 'CANCELADO', 'FINALIZADO'],
      headers: [
        {title: 'Cliente', key: 'nombreCompleto', sortable: true},
        {title: 'Apodo', key: 'apodo', sortable: true},
        {title: 'Modelo', key: 'modeloCamion', sortable: true},
        {title: 'Marca', key: 'marcaCamion', sortable: true},
        {title: 'Inicio', key: 'fechaInicio', sortable: true},
        {title: 'Fin', key: 'fechaFin', sortable: true},
        {title: 'Estado', key: 'estado', sortable: true}
      ],
    };
  },
  mounted() {
    this.cargarAlquileres();
  },
  computed: {
    filteredAlquileres() {
      if (!this.search) return this.alquileres;

      return this.alquileres.filter(alquiler => {
        const val = alquiler[this.searchField]
            ? alquiler[this.searchField].toString().toLowerCase()
            : '';
        return val.includes(this.search.toLowerCase());
      });
    }
  },
  methods: {
    cargarAlquileres() {
      this.isLoading = true;
      this.errorMessage = '';
      api
          .get('/api/alquileres/all')
          .then(response => {
            if (Array.isArray(response.data)) {
              // Procesar alquileres para ajustar disponibilidad del camión según estado
              this.alquileres = response.data.map(alquiler => {
                if (alquiler.camion) {
                  alquiler.camion.disponibilidad = (alquiler.estado === 'CANCELADO' || alquiler.estado === 'FINALIZADO');
                }
                return alquiler;
              });
            } else {
              this.errorMessage = 'Los datos no están en el formato esperado.';
            }
          })
          .catch(error => {
            console.error('Error al cargar alquileres:', error);
            this.errorMessage = 'Error al cargar los alquileres. Intenta más tarde.';
          })
          .finally(() => {
            this.isLoading = false;
          });
    },

    cambiarEstado(idAlquiler, nuevoEstado) {
      api
          .put(`/api/alquileres/${idAlquiler}/estado`, {nuevoEstado})
          .catch(error => {
            console.error('Error al cambiar estado:', error);
            this.errorMessage = 'No se pudo cambiar el estado.';
            this.cargarAlquileres(); // Revertir visual si falla
          });
    },
    estadoColor(estado) {
      switch (estado) {
        case 'PENDIENTE':
          return '#FFA500'; // naranja
        case 'CONFIRMADO':
          return '#4CAF50'; // verde
        case 'CANCELADO':
          return '#F44336'; // rojo
        case 'FINALIZADO':
          return '#2196F3'; // azul
        default:
          return '#9E9E9E'; // gris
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
