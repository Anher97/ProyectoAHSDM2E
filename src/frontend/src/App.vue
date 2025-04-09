<!-- src/App.vue -->
<template>
  <div id="app">
    <h1><router-link to="/login">Login</router-link></h1>
    <h1><router-link to="/crear-usuario">Crear Usuario</router-link></h1>
    <nav>
      <ul>
        <li><router-link to="/">Usuarios</router-link></li>
        <li><router-link to="/camiones">Camiones</router-link></li>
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
