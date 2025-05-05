<template>
  <div class="container">
    <h1>Crear Usuario</h1>
    <form @submit.prevent="crearUsuario">
      <div class="input-group">
        <label>Apodo:</label>
        <input v-model="nuevoUsuario.apodo"
               @input="validarCampo('apodo')"
               @blur="validarCampoVacio('apodo')"
               :class="{
                 'input-error': errores.apodo,
                 'input-valid': !errores.apodo && nuevoUsuario.apodo
               }"
               placeholder="Prueba"
        />
        <span v-if="errores.apodo" class="error">• {{ errores.apodo }}</span>
      </div>

      <div class="input-group">
        <label>Nombre:</label>
        <input v-model="nuevoUsuario.nombre"
               @input="validarCampo('nombre')"
               @blur="validarCampoVacio('nombre')"
               :class="{
                 'input-error': errores.nombre,
                 'input-valid': !errores.nombre && nuevoUsuario.nombre
               }"
               placeholder="Prueba"
        />
        <span v-if="errores.nombre" class="error">• {{ errores.nombre }}</span>
      </div>

      <div class="input-group">
        <label>Apellido:</label>
        <input v-model="nuevoUsuario.apellido"
               @input="validarCampo('apellido')"
               @blur="validarCampoVacio('apellido')"
               :class="{
                 'input-error': errores.apellido,
                 'input-valid': !errores.apellido && nuevoUsuario.apellido
               }"
               placeholder="Prueba"
        />
        <span v-if="errores.apellido" class="error">• {{ errores.apellido }}</span>
      </div>

      <div class="input-group">
        <label>Correo electrónico:</label>
        <input v-model="nuevoUsuario.email"
               @input="validarCampo('email')"
               @blur="validarCampoVacio('email')"
               :class="{
                 'input-error': errores.email,
                 'input-valid': !errores.email && nuevoUsuario.email
               }"
               placeholder="Prueba@prueba.com"
        />
        <span v-if="errores.email" class="error">• {{ errores.email }}</span>
      </div>

      <div class="input-group">
        <label>Contraseña:</label>
        <div class="password-container">
          <input :type="mostrarPassword ? 'text' : 'password'"
                 v-model="nuevoUsuario.password"
                 @input="validarCampo('password')"
                 @blur="validarCampoVacio('password')"
                 :class="{
                   'input-error': errores.password,
                   'input-valid': !errores.password && nuevoUsuario.password
                 }"
                 placeholder="Prueba123@"
          />
          <button
              type="button"
              class="toggle-password"
              @click="togglePassword"
              :title="mostrarPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'">
            {{ mostrarPassword ? '👁️' : '👁️‍🗨️' }}
          </button>
        </div>
        <span v-if="errores.password" class="error">• {{ errores.password }}</span>
      </div>

      <div class="input-group">
        <label>Rol:</label>
        <select v-model="nuevoUsuario.rol"
                @change="validarCampo('rol')"
                :class="{
                  'input-error': errores.rol,
                  'input-valid': !errores.rol && nuevoUsuario.rol
                }">
          <option>CLIENTE</option>
          <option>EMPLEADO</option>
          <option>ADMINISTRADOR</option>
        </select>
        <span v-if="errores.rol" class="error">• {{ errores.rol }}</span>
      </div>

      <button type="submit" :disabled="Object.keys(errores).length > 0">Crear Usuario</button>
    </form>

    <p v-if="mensaje" :class="{ 'success-message': mensajeExito, 'error-message': !mensajeExito }">{{ mensaje }}</p>
  </div>
</template>

<script setup>
import axios from 'axios'
import {ref, watch, onBeforeUnmount} from 'vue'
import {useRouter} from 'vue-router'
import {useStore} from 'vuex'
import {debounce} from 'lodash'

const router = useRouter()
const store = useStore()

const mensaje = ref('')
const mensajeExito = ref(false)
const errores = ref({})
const validando = ref({
  apodo: false,
  nombre: false,
  apellido: false,
  email: false,
  password: false,
  rol: false
})

// Mapeo de mensajes de error para campos vacíos
const errorMensajes = {
  apodo: 'El apodo es obligatorio',
  nombre: 'El nombre es obligatorio',
  apellido: 'El apellido es obligatorio',
  email: 'El correo electrónico es obligatorio',
  password: 'La contraseña es obligatoria',
  rol: 'El rol es obligatorio'
}

const mostrarPassword = ref(false) // Inicializa la variable para mostrar/ocultar la contraseña

// Al cambiar el estado de mostrarPassword, se debería actualizar el campo input automáticamente.
const togglePassword = () => {
  mostrarPassword.value = !mostrarPassword.value
}

const nuevoUsuario = ref({
  apodo: '',
  nombre: '',
  apellido: '',
  email: '',
  password: '',
  rol: 'CLIENTE'
})

// Control de pendientes de validación para cancelarlas al salir
const pendingValidations = ref([])

// Limpia las solicitudes pendientes al desmontar el componente
onBeforeUnmount(() => {
  pendingValidations.value.forEach(controller => {
    if (controller) controller.abort()
  })
})

// Crear una función debounced para no sobrecargar el servidor
const validacionDebounced = debounce(async (campo) => {
  // Si el campo está vacío, agrega inmediatamente un error
  if (!nuevoUsuario.value[campo] || nuevoUsuario.value[campo].trim() === '') {
    errores.value[campo] = errorMensajes[campo]
    errores.value = {...errores.value}
    return
  }

  validando.value[campo] = true

  try {
    // Crear un objeto con solo el campo a validar
    const campoAValidar = {}
    campoAValidar[campo] = nuevoUsuario.value[campo]

    // Crear un AbortController para esta solicitud
    const controller = new AbortController()
    pendingValidations.value.push(controller)

    await axios.post('http://localhost:8080/api/usuarios/validar-campo', campoAValidar, {
      withCredentials: true,
      signal: controller.signal
    })

    // Si no hay error, limpiar el error para este campo
    if (errores.value[campo]) {
      delete errores.value[campo]
      errores.value = {...errores.value}
    }

    // Eliminar el controlador de la lista
    const index = pendingValidations.value.indexOf(controller)
    if (index !== -1) {
      pendingValidations.value.splice(index, 1)
    }
  } catch (error) {
    if (error.name === 'AbortError' || error.name === 'CanceledError') {
      // La solicitud fue cancelada, no hacer nada
      return
    }

    if (error.response && error.response.status === 400 && typeof error.response.data === 'object') {
      // Actualizar solo el error del campo actual
      if (error.response.data[campo]) {
        errores.value[campo] = error.response.data[campo]
      }
    }
  } finally {
    validando.value[campo] = false
  }
}, 300)

const validarCampo = (campo) => {
  validacionDebounced(campo)
}

// Función para validar campos vacíos cuando el usuario sale del campo (blur)
const validarCampoVacio = (campo) => {
  if (!nuevoUsuario.value[campo] || nuevoUsuario.value[campo].trim() === '') {
    errores.value[campo] = errorMensajes[campo]
    errores.value = {...errores.value}
  }
}

const validarFormularioCompleto = async () => {
  // Validar primero todos los campos vacíos
  Object.keys(nuevoUsuario.value).forEach(campo => {
    validarCampoVacio(campo)
  })

  // Si ya hay errores, no continuar con la validación del backend
  if (Object.keys(errores.value).length > 0) {
    return false
  }

  try {
    await axios.post('http://localhost:8080/api/usuarios/validar', nuevoUsuario.value, {
      withCredentials: true
    })
    return true
  } catch (error) {
    if (error.response && error.response.status === 400 && typeof error.response.data === 'object') {
      errores.value = error.response.data
    }
    return false
  }
}

const crearUsuario = async () => {
  mensaje.value = ''
  mensajeExito.value = false

  // Cancelar todas las validaciones pendientes
  pendingValidations.value.forEach(controller => {
    if (controller) controller.abort()
  })
  pendingValidations.value = []

  // Validar todo el formulario antes de enviar
  const formularioValido = await validarFormularioCompleto()
  if (!formularioValido) {
    mensaje.value = '❌ Por favor, corrige los errores antes de continuar'
    mensajeExito.value = false
    return
  }

  try {
    await axios.post('http://localhost:8080/api/usuarios/crear', nuevoUsuario.value, {
      withCredentials: true
    })

    // Si la creación fue exitosa, loguea al usuario y redirige
    const formData = new URLSearchParams()
    formData.append('username', nuevoUsuario.value.apodo)
    formData.append('password', nuevoUsuario.value.password)

    await axios.post('http://localhost:8080/api/login', formData, {
      withCredentials: true,
      headers: {'Content-Type': 'application/x-www-form-urlencoded'}
    })

    mensajeExito.value = true
    mensaje.value = '✅ Usuario creado correctamente'

    // Limpiar validaciones pendientes para evitar errores después de redireccionar
    pendingValidations.value.forEach(controller => {
      if (controller) controller.abort()
    })
    pendingValidations.value = []

    // Redireccionar después de un breve delay para que el usuario vea el mensaje de éxito
    setTimeout(() => {
      this.$store.dispatch('login')
      router.push('/')
    }, 1500)
  } catch (error) {
    mensajeExito.value = false
    if (error.response && error.response.status === 400 && typeof error.response.data === 'object') {
      errores.value = error.response.data
      mensaje.value = '❌ Verifica los campos con errores'
    } else {
      mensaje.value = '❌ Error en la creación o login'
    }
    console.error('❌ Error:', error)
  }
}
</script>

<style scoped>
.container {
  max-width: 400px;
  margin: auto;
  padding: 1rem;
}

.input-group {
  display: flex;
  flex-direction: column;
  margin-bottom: 0.5rem;
  position: relative;
}

input,
select {
  width: 100%;
  padding: 8px;
  border-radius: 4px;
  border: 1px solid #ccc;
  transition: border 0.3s;
  box-sizing: border-box;
  height: 40px; /* Aseguramos que el alto del input sea consistente */
}

/* Estilos para el contenedor de la contraseña */
.password-container {
  display: flex;
  width: 100%;
  align-items: center; /* Asegura que el botón y el input estén alineados verticalmente */
}

.password-container input {
  flex: 0 0 80%; /* El input ocupa el 80% */
  height: 40px; /* Mantiene la altura consistente con otros campos */
}

.password-container button {
  flex: 0 0 20%; /* El botón ocupa el 20% */
  background-color: #4CAF50; /* Coloca el color verde para el botón */
  border: none;
  cursor: pointer;
  font-size: 18px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 0;
  color: white; /* Asegura que el color del botón sea blanco */
  height: 40px; /* Aseguramos que el botón tenga la misma altura que el input */
}

.password-container button:hover {
  background-color: #45a049; /* Un color más oscuro al pasar el ratón */
}

/* Estilo para el input error y validación */
.input-error,
.input-valid {
  border-width: 2px;
  padding: 7px;
}

.input-error {
  border-color: red;
}

.input-valid {
  border-color: green;
}

button {
  width: 100%;
  margin-top: 1rem;
  padding: 10px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

button:hover:not(:disabled) {
  background-color: #45a049;
}

.error {
  color: red;
  font-size: 0.85rem;
  margin-top: -2px;
  margin-bottom: 5px;
  display: block;
}

.success-message {
  color: green;
  font-weight: bold;
}

.error-message {
  color: red;
  font-weight: bold;
}
</style>