<template>
  <div class="detalle">
    <div v-if="camion">
      <h2>{{ camion.marca }} {{ camion.modelo }}</h2>
      <p><strong>Año:</strong> {{ camion.anio }}</p>
      <p><strong>Precio por día:</strong> {{ camion.precioPorDia }}</p>
      <p><strong>Descripción:</strong> {{ camion.descripcion }}</p>
      <p>
        <strong>Disponible:</strong>
        <span :class="camion.disponibilidad ? 'check' : 'error'">
          {{ camion.disponibilidad ? 'Sí' : 'No' }}
        </span>
      </p>
      <img :src="`http://localhost:8080/img/camiones/${camion.imagen}`" alt="Imagen del camión" />
    </div>
    <div v-else>
      <p>Camión no encontrado.</p>
    </div>
  </div>
</template>

<script>
import api from '../http';

export default {
  data() {
    return {
      camion: null
    };
  },
  mounted() {
    const marca = decodeURIComponent(this.$route.params.marca);
    const modelo = decodeURIComponent(this.$route.params.modelo);

    api.get(`/api/camiones/marca-modelo`, {
      params: { marca, modelo }
    })
        .then(res => {
          this.camion = res.data;
        })
        .catch(err => {
          console.error('Error cargando el camión:', err);
        });
  }
};
</script>

<style scoped>
.detalle {
  max-width: 600px;
  margin: 40px auto;
  padding: 20px;
  border-radius: 10px;
  background: #f5f5f5;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  text-align: center;
}
.detalle img {
  width: 100%;
  height: 300px;
  object-fit: cover;
  border-radius: 8px;
  margin-top: 20px;
}
.check {
  color: green;
  font-weight: bold;
}
.error {
  color: red;
  font-weight: bold;
}
</style>
