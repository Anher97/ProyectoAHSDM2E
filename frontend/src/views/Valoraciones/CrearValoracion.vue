<template>
  <v-container>
    <h1>Crear Valoración</h1>

    <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>

    <v-form @submit.prevent="enviarValoracion">
      <v-textarea
          v-model="comentario"
          label="Comentario"
          rows="4"
          required
      ></v-textarea>

      <v-toolbar-title class="mb-2">Puntuación</v-toolbar-title>
      <v-rating
          v-model="puntuacion"
          length="5"
          color="amber"
          background-color="grey lighten-2"
          large
          required
          class="mb-4"
      ></v-rating>

      <!-- Botón justo debajo del v-rating -->
      <v-btn color="primary" type="submit" block>
        Enviar Valoración
      </v-btn>
    </v-form>
  </v-container>
</template>

<script>
import api from '../../http.js';

export default {
  name: 'crearValoracion',
  data() {
    return {
      comentario: '',
      puntuacion: null,
      error: ''
    };
  },
  methods: {
    enviarValoracion() {
      const { marca, modelo, apodo } = this.$route.query;

      api
          .post('/api/valoraciones/por-nombre', null, {
            params: {
              marca,
              modelo,
              apodo,
              comentario: this.comentario,
              puntuacion: this.puntuacion
            }
          })
          .then(() => {
            alert('¡Gracias por tu valoración!. Esperamos volver a verte pronto.');
            this.$router.push({ name: 'PerfilActual' }); // Asegúrate que este nombre existe en tu router
          })
          .catch(() => {
            this.error = 'No se pudo enviar la valoración.';
          });
    }
  }
};
</script>
