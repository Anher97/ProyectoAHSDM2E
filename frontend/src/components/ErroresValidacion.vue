<template>
  <v-card class="pa-4" color="red-lighten-5">
    <v-card-title class="text-h6 text-red-darken-2">
      <v-icon class="me-2">mdi-alert-circle</v-icon>
      Errores de validación
    </v-card-title>

    <v-list>
      <v-list-item v-if="errores.apodo">
        <v-list-item-content>
          <v-list-item-title class="error-text">• Apodo: {{ errores.apodo }}</v-list-item-title>
        </v-list-item-content>
      </v-list-item>

      <v-list-item v-if="errores.nombre">
        <v-list-item-content>
          <v-list-item-title class="error-text">• Nombre: {{ errores.nombre }}</v-list-item-title>
        </v-list-item-content>
      </v-list-item>

      <v-list-item v-if="errores.apellido">
        <v-list-item-content>
          <v-list-item-title class="error-text">• Apellido: {{ errores.apellido }}</v-list-item-title>
        </v-list-item-content>
      </v-list-item>

      <v-list-item v-if="errores.email">
        <v-list-item-content>
          <v-list-item-title class="error-text">• Correo electrónico: {{ errores.email }}</v-list-item-title>
        </v-list-item-content>
      </v-list-item>

      <v-list-item v-if="errores.telefono">
        <v-list-item-content>
          <v-list-item-title class="error-text">• Teléfono: {{ errores.telefono }}</v-list-item-title>
        </v-list-item-content>
      </v-list-item>
    </v-list>
  </v-card>
</template>

<script>
export default {
  name: 'ErroresValidacion',

  props: {
    errores: {
      type: Object,
      default: () => ({})
    }
  }
}
</script>

<style scoped>
.error-text {
  color: red;
  font-size: 0.875rem;
}
</style>