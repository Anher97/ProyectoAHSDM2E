<template>
  <v-container fluid class="py-6 px-4">
    <v-row>
      <v-col cols="12" md="3">
        <v-card class="pa-4 fill-height d-flex flex-column justify-space-between">
          <div>
            <!-- FILTRO POR MARCA -->
            <v-select
                v-model="filtroMarca"
                :items="marcasDisponibles"
                label="Filtrar por marca"
                prepend-inner-icon="mdi-truck"
                clearable
                dense
            />

            <!-- FILTRO POR PRECIO -->
            <div class="mt-6">
              <label class="text-subtitle-2">Precio máximo (€)</label>
              <v-slider
                  v-model="filtroPrecioMaximo"
                  :max="precioMaximo"
                  :min="precioMinimo"
                  step="10"
                  class="mt-2"
                  thumb-label
                  hide-details
                  dense
              />
              <div class="text-caption text-right mt-1">Hasta {{ filtroPrecioMaximo }} €</div>
            </div>

            <!-- FILTRO POR VALORACIÓN -->
            <div class="mt-6">
              <label class="text-subtitle-2 d-block mb-2">Valoración mínima</label>
              <v-rating
                  v-model="filtroValoracionMinima"
                  color="amber"
                  background-color="grey lighten-1"
                  dense
                  half-increments
              />
            </div>

          </div>

        </v-card>
      </v-col>
      <!-- Contenido principal -->
      <v-col cols="12" md="9">
        <v-row dense>
          <v-col
              v-for="camion in camionesFiltrados"
              :key="camion.idCamion"
              cols="12"
              sm="6"
              md="4"
          >
            <v-card
                class="transition-card camion-card igual-altura"
                color="surface"
                elevation="6"
                rounded="lg"
                @click="verDetalle(camion)"
                :class="{ 'hovered': hover === camion.idCamion }"
                @mouseover="hover = camion.idCamion"
                @mouseleave="hover = null"
            >
              <v-img
                  :src="`http://localhost:8080/img/camiones/${camion.imagen}`"
                  height="200px"
                  cover
                  class="rounded-t-lg"
              />

              <v-card-title class="text-h6 font-weight-bold pt-4 pb-2">
                {{ camion.marca }} {{ camion.modelo }}
              </v-card-title>

              <v-card-subtitle class="text-subtitle-2 text-grey-darken-1">
                Año: {{ camion.anio }} • Precio/día: <strong>{{ camion.precioPorDia }} €</strong>
              </v-card-subtitle>

              <v-divider class="my-2"/>

              <v-card-text class="text-body-2 pb-2">
                {{ camion.descripcion }}
              </v-card-text>

              <v-card-actions class="px-4 pb-4">
                <div class="d-flex flex-column align-center w-100">
                  <v-rating
                      :model-value="getPromedioValoraciones(camion.valoraciones)"
                      color="amber"
                      half-increments
                      readonly
                      size="small"
                  />
                  <span class="text-caption text-grey-darken-1 mt-1">
      ({{ camion.valoraciones?.length || 0 }} valoraciones)
    </span>
                </div>
              </v-card-actions>
            </v-card>
          </v-col>
        </v-row>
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
      filtroMarca: '',
      marcasDisponibles: [], // <- NUEVO
      imageDimensions: reactive({}),
      filtroValoracionMinima: 0,
      filtroPrecioMaximo: 0,
    };
  },
  mounted() {
    api.get('/api/camiones')
        .then((response) => {
          this.camiones = response.data;

          const marcas = new Set(this.camiones.map(c => c.marca));
          this.marcasDisponibles = Array.from(marcas);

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

          this.$nextTick(() => {
            this.filtroPrecioMaximo = this.precioMaximo;
          });
        })
        .catch((error) => {
          console.error('Error fetching camiones:', error);
        });
  },

  computed: {
    camionesDisponibles() {
      return this.camiones.filter(camion => camion.disponibilidad);
    },
    camionesFiltrados() {
      return this.camionesDisponibles.filter(camion => {
        const coincideMarca = this.filtroMarca
            ? camion.marca === this.filtroMarca
            : true;

        const coincidePrecio = camion.precioPorDia <= this.filtroPrecioMaximo;

        const promedio = this.getPromedioValoraciones(camion.valoraciones);
        const coincideValoracion = promedio >= this.filtroValoracionMinima;

        return coincideMarca && coincidePrecio && coincideValoracion;
      });
    },

    precioMinimo() {
      const disponibles = this.camionesDisponibles;
      if (disponibles.length === 0) return 0;
      return Math.min(...disponibles.map(c => c.precioPorDia));
    },

    precioMaximo() {
      const disponibles = this.camionesDisponibles;
      if (disponibles.length === 0) return 0;
      return Math.max(...disponibles.map(c => c.precioPorDia));
    },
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
.camion-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
  background-color: #fff;
}

.camion-card.hovered {
  transform: scale(1.02);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.transition-img {
  transition: height 0.5s ease-in-out;
}

.v-card-title,
.v-card-subtitle {
  padding-left: 16px;
  padding-right: 16px;
}

.v-card-text {
  padding-left: 16px;
  padding-right: 16px;
}

.v-card-actions {
  padding-left: 16px;
  padding-right: 16px;
}

.camion-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
  background-color: #fff;
}

.camion-card.hovered {
  transform: scale(1.02);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

/* Establece altura mínima uniforme */
.igual-altura {
  display: flex;
  flex-direction: column;
  min-height: 480px; /* Ajusta según contenido */
}

/* Espaciado y transiciones */
.v-card-title,
.v-card-subtitle,
.v-card-text,
.v-card-actions {
  padding-left: 16px;
  padding-right: 16px;
}


.transition-img {
  transition: height 0.5s ease-in-out;
}

/* Mejor contraste automático para texto y paddings consistentes */
.v-card-title,
.v-card-subtitle,
.v-card-text,
.v-card-actions {
  padding-left: 16px;
  padding-right: 16px;
}

/* Si quieres mejorar contraste en dark, puedes usar: */
.v-theme--dark .camion-card.hovered {
  box-shadow: 0 6px 20px rgba(255, 255, 255, 0.05);
}

</style>
