<template>
  <v-container fluid class="py-10 px-4">
    <v-row justify="center">
      <v-col cols="12" md="10" lg="8">
        <v-sheet v-if="camion" elevation="3" rounded="lg" class="pa-6 bg-surface">
          <v-row>
            <!-- Columna izquierda -->
            <v-col cols="12" md="6">
              <h2 class="text-h5 mb-4 font-weight-bold">
                {{ camion.marca }} {{ camion.modelo }}
              </h2>

              <v-img
                  :src="`http://localhost:8080/img/camiones/${camion.imagen}`"
                  alt="Imagen del camión"
                  height="350"
                  class="mb-4 rounded-lg bordered-img"
              />
              <div class="d-flex align-center mb-4">
                <v-rating
                    :model-value="getPromedioValoraciones()"
                    color="yellow darken-2"
                    half-increments
                    readonly
                    size="small"
                />
                <span class="ml-2 text-body-2 text-grey-darken-1">
                  ({{ valoraciones.length }} valoraciones)
                </span>
              </div>

              <v-list density="compact" class="camion-info">

                <v-list-item>
                  <v-list-item-title class="text-subtitle-1">
                    <strong>Año:</strong> {{ camion.anio }}
                  </v-list-item-title>
                </v-list-item>

                <v-list-item>
                  <v-list-item-title class="text-subtitle-1">
                    <strong>Precio por día: </strong>
                    <span class="text-green-darken-2 font-weight-medium"> {{ camion.precioPorDia }} €</span>
                  </v-list-item-title>
                </v-list-item>

                <v-list-item class="align-start">
                  <v-list-item-title class="text-subtitle-1 mb-1">
                    <strong>Descripción:</strong>
                  </v-list-item-title>
                  <v-list-item-subtitle class="text-body-2 white-space-pre-line">
                    {{ camion.descripcion }}
                  </v-list-item-subtitle>
                </v-list-item>

                <v-list-item v-if="['ADMINISTRADOR', 'EMPLEADO'].includes(rolUsuario)">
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

            <!-- Columna Derecha: Valoraciones -->
            <v-col cols="12" md="6">
              <h3 class="text-h6 font-weight-medium mb-4">Valoraciones</h3>

              <div v-if="valoraciones.length">
                <v-card
                    v-for="(val, index) in valoraciones"
                    :key="index"
                    class="mb-3"
                    elevation="1"
                    outlined
                >
                  <v-card-text calss="text-body-2">
                    <v-rating
                        :model-value="val.puntuacion"
                        color="amber"
                        half-increments
                        readonly
                        size="small"
                    />
                    <div class="mt-2">
                      <strong>Comentario:</strong>
                      <p>{{ val.comentario }}</p>
                    </div>
                  </v-card-text>
                </v-card>
              </div>

              <v-alert
                  v-else
                  type="info"
                  border="start"
                  variant="tonal"
                  color="blue"
              >
                Este camión aún no tiene valoraciones.
              </v-alert>
            </v-col>
          </v-row>

          <!-- Botón de Alquiler -->
          <v-row justify="center" class="mt-6">
            <v-btn
                color="primary"
                size="large"
                rounded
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

<script setup>
import {computed, onMounted, ref} from 'vue'
import {useStore} from 'vuex'
import {useRoute, useRouter} from 'vue-router'
import api from '../../http.js'

const store = useStore()
const route = useRoute()
const router = useRouter()

const rolUsuario = computed(() => store.getters.rolUsuario)

const camion = ref(null)
const valoraciones = ref([])

function irACrearAlquiler() {
  router.push({
    name: 'CrearAlquiler',
    query: {
      marca: camion.value.marca,
      modelo: camion.value.modelo,
    },
  })
}

// Obtener promedio de valoraciones
function getPromedioValoraciones() {
  if (!valoraciones.value.length) return 0
  const suma = valoraciones.value.reduce((acc, val) => acc + val.puntuacion, 0)
  return (suma / valoraciones.value.length).toFixed(1)
}

// Obtener datos del camión y valoraciones
onMounted(() => {
  const marca = decodeURIComponent(route.params.marca)
  const modelo = decodeURIComponent(route.params.modelo)

  api.get('/api/camiones/marca-modelo', {params: {marca, modelo}})
      .then(res => {
        camion.value = res.data

        return api.get(`/api/valoraciones/camion/${camion.value.idCamion}`)
      })
      .then(res => {
        valoraciones.value = res.data
      })
      .catch(err => {
        console.error('Error cargando datos del camión:', err)
      })
})
</script>

<style scoped>
.bordered-img {
  border: 4px solid #e0e0e0;
}

.camion-info .v-list-item-subtitle {
  white-space: pre-line !important; /* Permite saltos de línea si existen */
  overflow: visible !important;
  text-overflow: unset !important;
  display: block !important;
  max-height: none !important;
}


</style>
