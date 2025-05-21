<template>
  <v-container fluid class="py-10">
    <v-row justify="center">
      <v-col cols="12" md="10" lg="8">
        <v-sheet v-if="camion" elevation="4" rounded class="pa-6">
          <v-row>
            <v-col cols="12" md="6">
              <h2 class="text-h5 mb-4">{{ camion.marca }} {{ camion.modelo }}</h2>

              <v-img
                  :src="`http://localhost:8080/img/camiones/${camion.imagen}`"
                  alt="Imagen del camión"
                  height="350"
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
                  <v-list-item-content>
                    <strong>Descripción:</strong>
                    <p style="margin: 0;">{{ camion.descripcion }}</p>
                  </v-list-item-content>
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
            </v-col>

            <v-col cols="12" md="6">
              <h3 class="text-h6 mb-4">Valoraciones</h3>

              <div v-if="valoraciones.length">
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
              </div>

              <v-alert v-else type="info" border="start" variant="tonal" color="blue">
                Este camión aún no tiene valoraciones.
              </v-alert>
            </v-col>
          </v-row>

          <v-row justify="center" class="mt-6">
            <v-btn
                color="primary"
                @click="irACrearAlquiler"
            >
              Realizar Alquiler
            </v-btn>

          </v-row>

        </v-sheet>
      </v-col>
    </v-row>
  </v-container>
</template>

<script>
import api from '../http';
import ListaCamiones from "@/views/ListaCamiones.vue";

export default {
  data() {
    return {
      camion: null,
      valoraciones: [],
    };
  },
  methods: {
    irACrearAlquiler() {
      this.$router.push({
        name: 'CrearAlquiler',
        query: {
          marca: this.camion.marca,
          modelo: this.camion.modelo,
        }
      });
    }
  },
  mounted() {
    const marca = decodeURIComponent(this.$route.params.marca);
    const modelo = decodeURIComponent(this.$route.params.modelo);

    api.get(`/api/camiones/marca-modelo`, {
      params: {marca, modelo}
    })
        .then(res => {
          this.camion = res.data;

          // Cargar valoraciones del camión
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

