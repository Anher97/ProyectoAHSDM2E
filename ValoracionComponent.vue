<template>
  <div>
    <h2>Valoraciones del Camión</h2>
    <div v-if="valoraciones.length > 0">
      <div v-for="valoracion in valoraciones" :key="valoracion.idValoracion">
        <p><strong>Usuario:</strong> {{ valoracion.usuario.nombre }}</p>
        <p><strong>Puntuación:</strong> {{ valoracion.puntuacion }} estrellas</p>
        <p><strong>Comentario:</strong> {{ valoracion.comentario }}</p>
      </div>
    </div>
    <div v-else>
      <p>No hay valoraciones aún.</p>
    </div>

    <h3>Deja tu valoración</h3>
    <form @submit.prevent="enviarValoracion">
      <label for="puntuacion">Puntuación (1-5):</label>
      <input type="number" v-model="puntuacion" min="1" max="5" required />

      <label for="comentario">Comentario:</label>
      <textarea v-model="comentario" placeholder="Escribe tu comentario..." required></textarea>

      <button type="submit">Enviar valoración</button>
    </form>
  </div>
</template>

<script>
export default {
  data() {
    return {
      valoraciones: [],
      puntuacion: 1,
      comentario: "",
      camionId: 1, // Id del camión en la que estamos trabajando (esto puede cambiar dinámicamente)
      usuarioId: 1 // Este sería el ID del usuario logueado
    };
  },
  methods: {
    async obtenerValoraciones() {
      try {
        const response = await fetch(`/valoraciones/camion/${this.camionId}`);
        this.valoraciones = await response.json();
      } catch (error) {
        console.error("Error obteniendo las valoraciones:", error);
      }
    },
    async enviarValoracion() {
      try {
        const response = await fetch("/valoraciones/crear", {
          method: "POST",
          headers: {
            "Content-Type": "application/json"
          },
          body: JSON.stringify({
            camionId: this.camionId,
            usuarioId: this.usuarioId,
            comentario: this.comentario,
            puntuacion: this.puntuacion
          })
        });
        const nuevaValoracion = await response.json();
        this.valoraciones.push(nuevaValoracion);
        this.comentario = "";
        this.puntuacion = 1;
      } catch (error) {
        console.error("Error enviando la valoración:", error);
      }
    }
  },
  created() {
    this.obtenerValoraciones();
  }
};
</script>

<style scoped>
/* Estilos para la sección de valoraciones */
</style>
