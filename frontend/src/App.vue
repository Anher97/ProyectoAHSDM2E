<!-- src/App.vue -->
<template>
  <div id="app">
    <Header />
    <div class="content">
      <router-view/>
    </div>
    <Footer />
  </div>
</template>

<script>
import Header from "@/components/Header.vue";
import Footer from "@/components/Footer.vue";

export default {
  name: 'App',
  components: {
    Header,
    Footer
  },

  mounted() {
    this.$store.dispatch('checkSession');
  }

}
</script>

<style>
/* Estilo global para asegurarse de que el footer se mantenga al final */
html, body {
  height: 100%;
  margin: 0;
}
#app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;  /* Garantiza que el contenido ocupe al menos toda la altura de la pantalla */
}

.content{
  flex: 1;
}



</style>
