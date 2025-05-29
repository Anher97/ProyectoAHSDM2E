<template>
  <div>
    <v-list>
      <v-list-item
          v-for="alquiler in alquileres"
          :key="alquiler.idAlquiler"
          class="mb-4"
      >
        <div class="bordered-list-item">
          <v-list-item-avatar size="80">
            <v-img :src="`${baseUrl}/${alquiler.camion.imagen}`" alt="Camión"/>
          </v-list-item-avatar>
          <v-list-item-content>
            <v-list-item-title>
              <strong>Camión:</strong> {{ alquiler.camion.marca }} {{ alquiler.camion.modelo }}
              ({{ alquiler.camion.anio }})
            </v-list-item-title>
            <div class="mt-2">
              <p><strong>Fecha inicio:</strong> {{ alquiler.fechaInicio }}</p>
              <p><strong>Fecha fin:</strong> {{ alquiler.fechaFin }}</p>
              <p>
                <strong>Estado:</strong>
                <span
                    :style="{
                      backgroundColor: estadoColor(alquiler.estado),
                      color: 'white',
                      padding: '4px 8px',
                      borderRadius: '4px'
                    }"
                >
                  {{ alquiler.estado }}
                </span>
              </p>
              <p><strong>Total pagado:</strong> {{ alquiler.total }} €</p>
              <p><strong>Descripción:</strong> {{ alquiler.camion.descripcion }}</p>
            </div>

            <v-row v-if="alquiler.estado === 'CONFIRMADO'" class="mt-2" dense>
              <v-col cols="6">
                <v-btn
                    color="red"
                    block
                    @click="cambiarEstado(alquiler.idAlquiler, 'CANCELADO', alquiler)"
                >
                  Cancelar alquiler
                </v-btn>
              </v-col>
              <v-col cols="6">
                <v-btn
                    color="blue"
                    block
                    @click="cambiarEstado(alquiler.idAlquiler, 'FINALIZADO', alquiler)"
                >
                  Finalizar alquiler
                </v-btn>
              </v-col>
            </v-row>
          </v-list-item-content>
        </div>
      </v-list-item>
      <v-divider v-if="alquileres.length"/>
    </v-list>

    <v-alert v-if="!alquileres.length" type="info">
      No hay alquileres registrados.
    </v-alert>
  </div>
</template>

<script>
export default {
  name: 'TabAlquileres',

  props: {
    alquileres: {
      type: Array,
      default: () => []
    },
    baseUrl: String
  },

  emits: ['cambiar-estado'],

  methods: {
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
    },

    cambiarEstado(idAlquiler, nuevoEstado, alquiler) {
      this.$emit('cambiar-estado', {
        idAlquiler,
        nuevoEstado,
        alquiler
      });
    }
  }
}
</script>

<style scoped>
.bordered-list-item {
  border-radius: 6px !important;
  padding: 12px !important;
  margin-bottom: 16px !important;

  /* Usa el color de fondo según el tema */
  background-color: var(--v-theme-surface) !important;

  /* Usa el color de borde según el tema */
  border: 1px solid var(--v-theme-border) !important;
}

</style>