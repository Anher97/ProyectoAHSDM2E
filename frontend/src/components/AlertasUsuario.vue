<template>
  <div>
    <v-alert
        type="error"
        v-if="error && Object.keys(errores).length === 0"
        class="mt-4"
        border="start"
        variant="tonal"
        color="red"
    >
      {{ error }}
    </v-alert>

    <v-alert
        type="success"
        v-if="mensaje"
        class="mt-4"
        border="start"
        variant="tonal"
        color="green"
    >
      {{ mensaje }}
    </v-alert>

    <v-alert
        type="error"
        v-if="error"
        class="mt-4"
        border="start"
        variant="tonal"
        color="red"
    >
      {{ error }}
    </v-alert>
  </div>
</template>

<script>
export default {
  name: 'AlertasUsuario',

  props: {
    error: String,
    mensaje: String,
    errores: Object
  }
}
</script>