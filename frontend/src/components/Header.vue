<template>
  <header>
    <div class="header-content">
      <nav v-if="!isLoggedIn">
        <ul>
          <li>
            <router-link to="/login">Login</router-link>
          </li>
          <li>
            <router-link to="/crear-usuario">Crear Usuario</router-link>
          </li>
        </ul>
      </nav>
      <nav v-if="isLoggedIn">
        <ul>
          <li>
            <router-link to="/usuarios">Usuarios</router-link>
          </li>
          <li>
            <router-link to="/camiones">Camiones</router-link>
          </li>
          <li>
            <router-link to="/logout">Cerrar sesión</router-link>
          </li>
        </ul>
      </nav>
    </div>
  </header>
</template>

<script>

import {mapGetters} from 'vuex';

export default {
  name: 'Header',


  computed: {
    ...mapGetters(['isLoggedIn'])
  }
}
</script>

<style scoped>
header {
  background-color: #f0f0f0;
  padding: 10px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

h1 {
  margin: 0;
}

nav ul {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
}

nav ul li {
  margin: 0 10px;
}
</style>
