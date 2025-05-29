<template>
  <div>
    <v-list>
      <v-list-item
          v-for="valoracion in valoraciones"
          :key="valoracion.idValoracion"
          class="mb-4"
      >
        <div class="bordered-list-item">
          <v-list-item-avatar size="80">
            <v-img :src="`${baseUrl}/${valoracion.camion.imagen}`" alt="Camión"/>
          </v-list-item-avatar>
          <v-list-item-content>
            <v-list-item-title>
              <strong>Camión:</strong> {{ valoracion.camion.marca }} {{ valoracion.camion.modelo }}
              ({{ valoracion.camion.anio }})
            </v-list-item-title>
            <div class="mt-2">
              <p><strong>Precio por día:</strong> {{ valoracion.camion.precioPorDia }} €</p>
              <p><strong>Descripción:</strong> {{ valoracion.camion.descripcion }}</p>
              <p><strong>Puntuación:</strong> {{ valoracion.puntuacion }}/5</p>
              <p><strong>Comentario:</strong> {{ valoracion.comentario }}</p>
            </div>
          </v-list-item-content>
        </div>
      </v-list-item>
      <v-divider v-if="valoraciones.length"/>
    </v-list>

    <v-alert v-if="!valoraciones.length" type="info">
      No hay valoraciones registradas.
    </v-alert>
  </div>
</template>

<script>
export default {
  name: 'TabValoraciones',

  props: {
    valoraciones: {
      type: Array,
      default: () => []
    },
    baseUrl: String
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