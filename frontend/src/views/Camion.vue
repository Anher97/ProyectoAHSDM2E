<template>
  <div>
    <h1>Camiones</h1>
    <ul>
      <li v-for="camion in camiones" :key="camion.idCamion">
        {{ camion.marca }} - {{ camion.modelo }} - {{ camion.anio }} -
        <span v-if="camion.disponibilidad" class="check">✔</span>
        <span v-else class="error">✘</span>
        - {{ camion.precioPorDia }} - {{ camion.descripcion }}
      </li>
    </ul>
  </div>
</template>

<script>
import api from '../http';

export default {
  data() {
    return {
      camiones: []
    };
  },
  mounted() {
    api.get('/api/camiones')  // Endpoint para obtener todos los camiones
        .then(response => {
          this.camiones = response.data;
        })
        .catch(error => {
          console.error('Error fetching camiones:', error);
        });
  }
};
</script>

<style scoped>
.check {
  color: green; /* Color verde para el check */
  font-size: 20px;
}

.error {
  color: red;  /* Color rojo para la X */
  font-size: 20px;
}
</style>
