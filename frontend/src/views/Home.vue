<template>
  <v-container fluid>
    <v-row>
      <v-col
          v-for="camion in camionesDisponibles"
          :key="camion.idCamion"
          cols="12"
          md="4"
      >
        <v-card
            @click="verDetalle(camion)"
            class="hoverable d-flex flex-column"
            :class="{'hovered': hover === camion.idCamion}"
            @mouseover="hover = camion.idCamion"
            @mouseleave="hover = null"
        >
          <v-img
              :src="`http://localhost:8080/img/camiones/${camion.imagen}`"
              :height="getImageHeight(camion.idCamion)"
              cover
              class="bordered-img transition-img"
              @load="onImageLoad(camion.idCamion)"
          ></v-img>

          <v-card-title class="text-wrap">
            {{ camion.marca }} - {{ camion.modelo }}
          </v-card-title>

          <v-card-subtitle>
            Año: {{ camion.anio }} <br/>
            Precio/día: ${{ camion.precioPorDia }}
          </v-card-subtitle>

          <v-card-text class="mt-auto">
            {{ camion.descripcion }}
            <div class="d-flex align-center mt-2">
              <v-rating
                  :model-value="getPromedioValoraciones(camion.valoraciones)"
                  color="yellow darken-2"
                  half-increments
                  readonly
                  size="small"
              />
              <span class="ml-2">({{ camion.valoraciones?.length || 0 }} valoraciones)</span>
            </div>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script>
import {reactive} from 'vue';
import api from '../http';

export default {
  data() {
    return {
      camiones: [],
      baseUrl: 'http://localhost:8080/img/camiones',
      hover: null,
      imageDimensions: reactive({}),
    };
  },

  mounted() {
    api
        .get('/api/camiones')
        .then((response) => {
          this.camiones = response.data;
          // Para cada camión, obtener sus valoraciones
          this.camiones.forEach(camion => {
            api.get(`/api/valoraciones/camion/${camion.idCamion}`)
                .then(res => {
                  camion.valoraciones = res.data;
                })
                .catch(err => {
                  console.error(`Error al obtener valoraciones del camión ${camion.idCamion}:`, err);
                  camion.valoraciones = [];
                });
          });
        })
        .catch((error) => {
          console.error('Error fetching camiones:', error);
        });
  },
  computed: {
    camionesDisponibles() {
      return this.camiones.filter(camion => camion.disponibilidad);
    }
  },
  methods: {
    onImageLoad(idCamion) {
      const img = new Image();
      img.src = `http://localhost:8080/img/camiones/${this.camiones.find(c => c.idCamion === idCamion).imagen}`;
      img.onload = () => {
        this.imageDimensions[idCamion] = {width: img.width, height: img.height};
      };
    },

    getImageHeight(idCamion) {
      const dimension = this.imageDimensions[idCamion];
      if (this.hover === idCamion && dimension) {
        return `${Math.min(dimension.height, 400)}px`;
      } else if (dimension) {
        return `${Math.min(dimension.height, 200)}px`;
      }
      return '200px';
    },

    getPromedioValoraciones(valoraciones) {
      if (!valoraciones || valoraciones.length === 0) return 0;
      const total = valoraciones.reduce((sum, val) => sum + val.puntuacion, 0);
      return (total / valoraciones.length).toFixed(1);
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

<style scoped>
.bordered-img {
  border: 2px solid #ccc;
  border-radius: 4px;
}

/* Agregar transición suave a la altura de la imagen */
.transition-img {
  transition: height 1s ease-in-out; /* Duración de 0.5 segundos */
}

/* Asegura que las columnas sean de igual altura */
.v-col {
  display: flex;
}

.v-card {
  flex-grow: 1;
  transition: all 1s ease-in-out;
}

.v-card.hovered {
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  z-index: 10;
  margin-bottom: 20px;
}

.v-card:not(.hovered) {
  margin-bottom: 10px;
}
</style>
