<!-- src/App.vue -->
<template>
  <div id="app">
    <nav>
      <ul>
        <li><router-link to="/">Usuarios</router-link></li>
        <li><router-link to="/camiones">Camiones</router-link></li>
        <li><router-link to="/valoraciones">Valoraciones</router-link></li>
      </ul>
    </nav>
    <router-view></router-view>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
/* Agrega estilos aquí */
</style>
