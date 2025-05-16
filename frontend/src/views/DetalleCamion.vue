<template>
  <v-container class="py-10">
    <v-row justify="center">
      <v-col cols="12" md="8" lg="6">
        <v-card v-if="camion" class="pa-4" elevation="4">
          <v-card-title class="text-h5">
            {{ camion.marca }} {{ camion.modelo }}
          </v-card-title>

          <v-card-text>
            <!-- Imagen del camión ajustada sin recorte y con borde -->
            <v-img
                :src="`http://localhost:8080/img/camiones/${camion.imagen}`"
                alt="Imagen del camión"
                height="300"
                class="mb-4 rounded border"
                contain
                :style="{ border: '5px solid #bbb', borderRadius: '8px' }"
            />

            <v-list dense>
              <v-list-item>
                <v-list-item-title><strong>Año:</strong> {{ camion.anio }}</v-list-item-title>
              </v-list-item>
              <v-list-item>
                <v-list-item-title><strong>Precio por día:</strong> {{ camion.precioPorDia }} €</v-list-item-title>
              </v-list-item>
              <v-list-item>
                <v-list-item-title><strong>Descripción:</strong> {{ camion.descripcion }}</v-list-item-title>
              </v-list-item>
              <v-list-item>
                <v-list-item-title>
                  <strong>Disponible:</strong>
                  <v-chip
                      :color="camion.disponibilidad ? 'green' : 'red'"
                      text-color="white"
                      small
                      class="ml-2"
                  >
                    {{ camion.disponibilidad ? 'Sí' : 'No' }}
                  </v-chip>
                </v-list-item-title>
              </v-list-item>
            </v-list>
          </v-card-text>

          <v-divider class="my-4"></v-divider>

          <v-card-subtitle class="text-h6 mb-2">Valoraciones</v-card-subtitle>

          <v-card-text v-if="valoraciones.length">
            <v-card
                v-for="(val, index) in valoraciones"
                :key="index"
                class="mb-3"
                outlined
            >
              <v-card-text>
                <v-rating
                    :model-value="val.puntuacion"
                    color="yellow darken-2"
                    half-increments
                    readonly
                    size="small"
                    density="compact"
                />
                <div class="mt-2">
                  <strong>Comentario:</strong>
                  <p>{{ val.comentario }}</p>
                </div>
              </v-card-text>
            </v-card>
          </v-card-text>
          <v-card-text v-else>
            <v-alert type="info" border="start" variant="tonal" color="blue">
              Este camión aún no tiene valoraciones.
            </v-alert>
          </v-card-text>
        </v-card>

        <v-alert v-else type="error" border="start" variant="tonal" color="red">
          Camión no encontrado.
        </v-alert>
      </v-col>
    </v-row>
  </v-container>
</template>

<script>
import api from '../http';

export default {
  data() {
    return {
      camion: null,
      valoraciones: [],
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

          // Una vez que tenemos el camión, obtenemos las valoraciones asociadas
          api.get(`/api/valoraciones/camion/${this.camion.idCamion}`)
              .then(res => {
                this.valoraciones = res.data;
              });
        })
        .catch(err => {
          console.error('Error cargando el camión:', err);
        });
  }
};
</script>
