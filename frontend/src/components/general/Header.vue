<template>
  <v-app-bar app color="primary" dark>
    <div class="d-flex align-center ml-4" @click="volverHome">
      <v-img
          :src="logo"
          alt="Logo"
          height="80"
          width="80"
          class="user-logo mr-2"
      />
      <div v-if="isLoggedIn" class="user-text">
        <div><strong>Bienvenido, {{ apodoUsuario }}</strong></div>
        <div><small>Rol: {{ rolUsuario }}</small></div>
      </div>
    </div>

    <v-spacer></v-spacer>

    <div v-if="!isLoggedIn">
      <v-btn to="/login" text>Iniciar sesión</v-btn>
      <v-btn to="/crear-usuario" text>Crear Usuario</v-btn>
    </div>

    <div v-else class="d-flex align-center">
      <v-btn to="/usuario" text>Mi Perfil</v-btn>
      <!-- Mostrar solo para ADMINISTRADOR y EMPLEADO -->
      <v-btn v-if="['ADMINISTRADOR', 'EMPLEADO'].includes(rolUsuario)" to="/usuarios" text>Usuarios</v-btn>
      <v-btn v-if="['ADMINISTRADOR', 'EMPLEADO'].includes(rolUsuario)" to="/camiones" text>Camiones</v-btn>
      <v-btn v-if="['ADMINISTRADOR', 'EMPLEADO'].includes(rolUsuario)" to="/alquileres" text>Alquileres</v-btn>
      <v-btn text @click="logout">Cerrar sesión</v-btn>
    </div>
    <!-- Botón de cambio de tema -->
    <v-tooltip location="bottom">
      <template #activator="{ props }">
        <v-btn
            v-bind="props"
            @click="toggleTheme"
            icon
            variant="text"
            class="mr-2"
            :aria-label="isDark ? 'Cambiar a tema claro' : 'Cambiar a tema oscuro'"
        >
          <v-icon>{{ isDark ? 'mdi-weather-sunny' : 'mdi-weather-night' }}</v-icon>
        </v-btn>
      </template>
      <span>{{ isDark ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro' }}</span>
    </v-tooltip>
  </v-app-bar>
</template>

<script setup>
import {computed} from 'vue'
import {useTheme} from 'vuetify'
import {useStore} from 'vuex'
import {useRouter} from 'vue-router'
import logo from '../../assets/logo.png'

const theme = useTheme()
const isDark = computed(() => theme.global.name.value === 'dark')

function toggleTheme() {
  const newTheme = isDark.value ? 'light' : 'dark'
  theme.global.name.value = newTheme
  localStorage.setItem('theme', newTheme)
}

const store = useStore()
const router = useRouter()

const isLoggedIn = computed(() => store.getters.isLoggedIn)
const apodoUsuario = computed(() => store.getters.apodoUsuario)
const rolUsuario = computed(() => store.getters.rolUsuario)

function logout() {
  router.push('/logout')
}

function volverHome() {
  router.push('/')
}
</script>
