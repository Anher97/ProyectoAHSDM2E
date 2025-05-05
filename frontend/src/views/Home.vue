<template>
  <div class="main">
    <div
        class="camionContainer"
        v-for="camion in camiones"
        :key="camion.idCamion"
        @click="verDetalle(camion)"
    >
      {{ camion.marca }} - {{ camion.modelo }} - {{ camion.anio }} -
      <span v-if="camion.disponibilidad" class="check">✔</span>
      <span v-else class="error">✘</span>
      - {{ camion.precioPorDia }} - {{ camion.descripcion }}
      <img :src="`http://localhost:8080/img/camiones/${camion.imagen}`" alt="Imagen del camion"/>
    </div>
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
    api.get('/api/camiones')
        .then(response => {
          this.camiones = response.data;
        })
        .catch(error => {
          console.error('Error fetching camiones:', error);
        });
  },
  methods: {
    verDetalle(camion) {
      // Navega a la ruta con marca y modelo como parámetros
      this.$router.push({
        name: 'DetalleCamion',
        params: {
          marca: encodeURIComponent(camion.marca),
          modelo: encodeURIComponent(camion.modelo)
        }
      });
    }
  }
};
</script>

<style scoped>
.main {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); /* Hace que sea responsive */
  gap: 20px;
  justify-items: center;
  padding: 20px;
  box-sizing: border-box;
}

.camionContainer {
  border: 1px solid #ccc;
  padding: 15px;
  border-radius: 10px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  text-align: center;
  background-color: #f9f9f9;
  box-sizing: border-box;
}

.camionContainer img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 8px;
  margin-top: 10px;
}

.check {
  color: green;
  font-size: 20px;
}

.error {
  color: red;
  font-size: 20px;
}

</style>
