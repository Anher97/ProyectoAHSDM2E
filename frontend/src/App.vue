<template>
  <v-app>
    <Header/>

    <v-main class="main-content">
      <router-view/>
    </v-main>

    <Footer/>
  </v-app>
</template>

<script setup>
import {onMounted, computed} from 'vue'
import {useTheme} from 'vuetify'
import {useStore} from 'vuex'

import Header from '@/components/general/Header.vue'
import Footer from '@/components/general/Footer.vue'

const store = useStore()
onMounted(() => {
  store.dispatch('checkSession')

  const savedTheme = localStorage.getItem('theme')
  if (savedTheme === 'dark' || savedTheme === 'light') {
    theme.global.name.value = savedTheme
  }
})

function toggleTheme() {
  const newTheme = isDark.value ? 'light' : 'dark'
  theme.global.name.value = newTheme
  localStorage.setItem('theme', newTheme)
}

const theme = useTheme()

const isDark = computed(() => theme.global.name.value === 'dark')
</script>

<style>
html, body {
  height: 100%;
  margin: 0;
}

.v-theme--light .v-card {
  border: 1px solid black;
}

/* Solo aplica cuando el tema es oscuro */
.v-theme--dark .v-card {
  border: 1px solid white;
}

/* Layout que asegura que el footer no esté siempre en el fondo */
.v-application {
  display: flex;
  flex-direction: column;
  height: 100vh; /* Asegura que el layout ocupe toda la altura */
}

/* Este estilo asegura que el contenido (v-main) crezca */
.main-content {
  flex-grow: 1; /* El contenido ocupa el espacio restante */
}

.footer {
  margin-top: auto; /* Esto hace que el footer se quede al final solo si es necesario */
}

/* Transición global suave para colores */
body, .v-application, .v-app-bar, .v-main, .v-footer, .v-card, .v-btn, .v-container, .v-img {
  transition: background-color 0.4s ease, color 0.4s ease, border-color 0.4s ease;
}


</style>
