<template>
  <v-container>

    <v-row>
      <!-- Columna de formulario -->
      <v-col cols="12" md="6">
        <v-card class="pa-4 rounded-lg elevation-10">
          <v-form @submit.prevent="crearUsuario">
            <v-card-title class="text-center text-h3">Crear usuario</v-card-title>
            <v-text-field
                label="Apodo"
                v-model="nuevoUsuario.apodo"
                @input="validarCampo('apodo')"
                @blur="validarCampoVacio('apodo')"
                :class="{
              'input-error': errores.apodo,
              'input-valid': !errores.apodo && nuevoUsuario.apodo
            }"
                :error-messages="errores.apodo ? [errores.apodo] : []"
                outlined
                dense
                clearable
            />
            <v-text-field
                label="Nombre"
                v-model="nuevoUsuario.nombre"
                @input="validarCampo('nombre')"
                @blur="validarCampoVacio('nombre')"
                :class="{
              'input-error': errores.nombre,
              'input-valid': !errores.nombre && nuevoUsuario.nombre
            }"
                :error-messages="errores.nombre ? [errores.nombre] : []"
                outlined
                dense
                clearable
            />
            <v-text-field
                label="Apellido"
                v-model="nuevoUsuario.apellido"
                @input="validarCampo('apellido')"
                @blur="validarCampoVacio('apellido')"
                :class="{
              'input-error': errores.apellido,
              'input-valid': !errores.apellido && nuevoUsuario.apellido
            }"
                :error-messages="errores.apellido ? [errores.apellido] : []"
                outlined
                dense
                clearable
            />
            <v-text-field
                label="Contraseña"
                v-model="nuevoUsuario.password"
                :type="mostrarPassword ? 'text' : 'password'"
                @input="validarCampo('password')"
                @blur="validarCampoVacio('password')"
                :class="{
      'input-error': errores.password,
      'input-valid': !errores.password && nuevoUsuario.password
    }"
                :error-messages="errores.password ? [errores.password] : []"
                outlined
                dense
                clearable
            >
              <template #append>
                <v-btn
                    icon
                    :class="['toggle-password-btn', mostrarPassword ? 'active' : '']"
                    @click="togglePassword"
                    variant="text"
                >
                  <v-icon>{{ mostrarPassword ? 'mdi-eye-off' : 'mdi-eye' }}</v-icon>
                </v-btn>
              </template>
            </v-text-field>
            <!-- Correo -->
            <v-text-field
                label="Correo electrónico"
                v-model="nuevoUsuario.email"
                @input="validarCampo('email')"
                @blur="validarCampoVacio('email')"
                :class="{
              'input-error': errores.email,
              'input-valid': !errores.email && nuevoUsuario.email
            }"
                :error-messages="errores.email ? [errores.email] : []"
                outlined
                dense
                clearable
            />
            <!-- Telefono -->
            <v-text-field
                label="Teléfono"
                v-model="nuevoUsuario.telefono"
                @input="validarCampo('telefono')"
                @blur="validarCampoVacio('telefono')"
                :class="{
            'input-error': errores.telefono,
            'input-valid': !errores.telefono && nuevoUsuario.telefono
          }"
                :error-messages="errores.telefono ? [errores.telefono] : []"
                outlined
                dense
                clearable
            />

            <!-- Botón de Submit -->
            <v-btn
                type="submit"
                color="primary"
                class="mt-4"
                :disabled="Object.keys(errores).length > 0"
                block
            >Registrarse
            </v-btn>
          </v-form>
        </v-card>
        <v-alert
            v-if="mensaje"
            :type="mensajeExito ? 'success' : 'error'"
            class="mt-4"
            border="start"
            elevation="2"
            variant="tonal"
            dismissible
        >
          {{ mensaje }}
        </v-alert>
      </v-col>

      <!-- Columna de errores -->
      <v-col cols="12" md="6">
        <v-card v-if="Object.keys(errores).length > 0" color="red-lighten-5" class="pa-4">
          <v-card-title  class="text-h6 text-red-darken-2"><v-icon class="me-2">mdi-alert-circle</v-icon> Errores</v-card-title>
        <v-list>
          <v-list-item v-if="errores.apodo">
            <v-list-item-content>
              <v-list-item-title class="error-text">• Apodo: {{ errores.apodo }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
          <v-list-item v-if="errores.nombre">
            <v-list-item-content>
              <v-list-item-title class="error-text">• Nombre: {{ errores.nombre }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
          <v-list-item v-if="errores.apellido">
            <v-list-item-content>
              <v-list-item-title class="error-text">• Apellido: {{ errores.apellido }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
          <v-list-item v-if="errores.email">
            <v-list-item-content>
              <v-list-item-title class="error-text">• Correo electrónico: {{ errores.email }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
          <v-list-item v-if="errores.telefono">
            <v-list-item-content>
              <v-list-item-title class="error-text">• Teléfono: {{ errores.telefono }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
          <v-list-item v-if="errores.password">
            <v-list-item-content>
              <v-list-item-title class="error-text">• Contraseña: {{ errores.password }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
        </v-list>
          </v-card>
      </v-col>
    </v-row>


  </v-container>
</template>

<script setup>
import axios from 'axios'
import {ref, onBeforeUnmount} from 'vue'
import {useRouter} from 'vue-router'
import {debounce} from 'lodash'

const router = useRouter()

const mensaje = ref('')
const mensajeExito = ref(false)
const errores = ref({})

const mostrarPassword = ref(false)
const togglePassword = () => {
  mostrarPassword.value = !mostrarPassword.value
}

const nuevoUsuario = ref({
  apodo: '',
  nombre: '',
  apellido: '',
  email: '',
  password: '',
  telefono: '',
  rol: 'CLIENTE' // Rol predeterminado a CLIENTE
})

const errorMensajes = {
  apodo: 'El apodo es obligatorio',
  nombre: 'El nombre es obligatorio',
  apellido: 'El apellido es obligatorio',
  email: 'El correo electrónico es obligatorio',
  password: 'La contraseña es obligatoria',
  telefono: 'El teléfono es obligatorio'
}

const validando = ref({
  apodo: false,
  nombre: false,
  apellido: false,
  email: false,
  password: false,
  telefono: false
})

const validacionDebounced = debounce(async (campo) => {
  if (!nuevoUsuario.value[campo] || nuevoUsuario.value[campo].trim() === '') {
    errores.value[campo] = errorMensajes[campo]
    errores.value = {...errores.value}
    return
  }

  validando.value[campo] = true

  try {
    const campoAValidar = {}
    campoAValidar[campo] = nuevoUsuario.value[campo]
    await axios.post('http://localhost:8080/api/usuarios/validar-campo', campoAValidar, {withCredentials: true})

    if (errores.value[campo]) {
      delete errores.value[campo]
      errores.value = {...errores.value}
    }
  } catch (error) {
    if (error.response && error.response.status === 400 && typeof error.response.data === 'object') {
      if (error.response.data[campo]) {
        errores.value[campo] = error.response.data[campo]
      }
    }
  } finally {
    validando.value[campo] = false
  }
}, 300)

const validarCampo = (campo) => {
  console.log('--- DEBUG VALIDACIÓN ---')
  console.log('Campo:', campo)
  console.log('Valor enviado:', nuevoUsuario.value[campo])
  console.log('Objeto completo:', JSON.stringify(nuevoUsuario.value, null, 2))
  console.log('--------------------------')

  // Continua con validación debounced (llamada al backend)
  validacionDebounced(campo);
}


const validarCampoVacio = (campo) => {
  if (!nuevoUsuario.value[campo] || nuevoUsuario.value[campo].trim() === '') {
    errores.value[campo] = errorMensajes[campo]
  }
  errores.value = {...errores.value}
}

const crearUsuario = async () => {
  if (Object.keys(errores.value).length === 0) {
    try {
      await axios.post('http://localhost:8080/api/usuarios/crear', nuevoUsuario.value, {
        withCredentials: true
      })
      mensajeExito.value = true
      mensaje.value = 'Usuario creado correctamente'


      // Espera 1.5 segundos para que el usuario vea el mensaje
      await new Promise(resolve => setTimeout(resolve, 1500))
      alert("Redirigiendo a inicio de sesión...")
      await router.push('/login')
    } catch (error) {
      console.error('Error completo:', error)
      mensajeExito.value = false
      mensaje.value = error.response?.data?.message || 'Error al crear el usuario'
    }
  }
}

onBeforeUnmount(() => {
  // Lógica si se necesita limpiar algo antes de desmontar el componente
})
</script>

<style scoped>
.input-error .v-input__control {
  border-color: red !important;
}

.input-valid .v-input__control {
  border-color: green !important;
}

.error-text {
  color: red;
  font-size: 0.875rem;
}

.success-message {
  color: green;
}

.error-message {
  color: red;
}

.toggle-password-btn {
  border: 1px solid #ccc;
  border-radius: 50%;
  padding: 4px;
  transition: all 0.3s ease;
}

.toggle-password-btn.active {
  border-color: #1976d2;
  background-color: #e3f2fd;
  color: #1976d2;
}

.error-text {
  color: red;
  font-size: 0.875rem;
  white-space: normal !important;
  word-break: break-word;
}

</style>
