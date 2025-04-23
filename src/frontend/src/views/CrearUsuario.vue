<template>
  <div class="container">
    <h1>Crear Usuario</h1>
    <form @submit.prevent="crearUsuario">
      <label>Apodo:</label>
      <input v-model="nuevoUsuario.apodo" required />

      <label>Nombre:</label>
      <input v-model="nuevoUsuario.nombre" required />

      <label>Apellido:</label>
      <input v-model="nuevoUsuario.apellido" required />

      <label>Email:</label>
      <input type="email" v-model="nuevoUsuario.email" required />

      <label>Password:</label>
      <input type="password" v-model="nuevoUsuario.password" required />

      <label>Rol:</label>
      <select v-model="nuevoUsuario.rol" required>
        <option>CLIENTE</option>
        <option>EMPLEADO</option>
        <option>ADMINISTRADOR</option>
      </select>

      <button type="submit">Crear Usuario</button>
    </form>

    <p v-if="mensaje">{{ mensaje }}</p>
  </div>
</template>


<script setup>
import axios from 'axios'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const mensaje = ref('')

const nuevoUsuario = ref({
  apodo: 'Prueba',
  nombre: 'Prueba',
  apellido: 'Prueba',
  email: 'Prueba@prueba.com',
  password: '1234',
  rol: 'EMPLEADO' // este ya estaba bien
})

/*const nuevoUsuario = ref({
  apodo: '',
  nombre: '',
  apellido: '',
  email: '',
  password: '',
  rol: 'CLIENTE' // o el rol que corresponda
})*/

const crearUsuario = async () => {
  try {
    // Crear el usuario
    await axios.post('http://localhost:8080/api/usuarios/crear', nuevoUsuario.value, {
      withCredentials: true
    })

    console.log('⏳ Esperando antes del login…')
    await new Promise(resolve => setTimeout(resolve, 1000)) // espera 1 segundo

    // Loguearlo automáticamente
    const formData = new URLSearchParams()
    formData.append('username', nuevoUsuario.value.email)
    formData.append('password', nuevoUsuario.value.password)

    await axios.post('http://localhost:8080/login', formData, {
      withCredentials: true,
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })

    console.log('✅ Usuario creado y logueado automáticamente')

    // Redirigir a otra página (por ejemplo al perfil)
    /*
    TODO Perfilar esto y ocmprobar qué es la property mensaje que aparece en la consola.
     */
    await router.push('/') // o donde quieras

  } catch (error) {
    console.error('❌ Error en la creación o login', error)
    mensaje.value = '❌ Error en la creación o login'
  }

}
</script>

<style scoped>
.container {
  max-width: 400px;
  margin: auto;
  padding: 1rem;
}
input, select {
  width: 100%;
  margin-bottom: 1rem;
}
button {
  width: 100%;
}
</style>
