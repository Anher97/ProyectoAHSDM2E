<template>
  <v-container class="py-10">
    <v-row justify="center">
      <v-col cols="12" md="8">
        <v-card elevation="4" class="pa-6">
          <v-card-title class="text-h5">Nuevo Alquiler</v-card-title>

          <v-card-subtitle v-if="camion">
            Camión: <strong>{{ camion.marca }} {{ camion.modelo }}</strong>
          </v-card-subtitle>

          <v-card-subtitle v-if="usuario">
            Usuario: <strong>{{ usuario.nombre }} {{ usuario.apellido }}</strong>
          </v-card-subtitle>

          <v-card-text>
            <v-form @submit.prevent="crearAlquiler">
              <v-row dense>
                <v-col cols="12" md="6">
                  <v-date-picker
                      v-model="fechaInicio"
                      label="Fecha de Inicio"
                      :min="hoy"
                      required
                  />
                  <div v-if="errorFechaInicio" class="error-message">{{ errorFechaInicio }}</div>
                </v-col>

                <v-col cols="12" md="6">
                  <v-date-picker
                      v-model="fechaFin"
                      label="Fecha de Fin"
                      :min="minFechaFin"
                      required
                  />
                  <div v-if="errorFechaFin" class="error-message">{{ errorFechaFin }}</div>
                </v-col>
              </v-row>

              <v-btn
                  type="submit"
                  color="primary"
                  class="mt-4"
                  :disabled="!formValido"
              >
                Confirmar Alquiler
              </v-btn>
            </v-form>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import api from '../../http.js'

const route = useRoute()
const router = useRouter()
const store = useStore()

const marca = ref(route.query.marca)
const modelo = ref(route.query.modelo)

const camion = ref(null)
const usuario = ref(null)

const apodoUsuario = computed(() => store.getters.apodoUsuario)

// Siempre usar objeto Date
const fechaInicio = ref(new Date())
const fechaFin = ref(null)

// Usar fecha mínima para el picker como string ISO (yyyy-MM-dd)
const hoy = new Date().toISOString().split('T')[0]

// Errores de validación
const errorFechaInicio = ref('')
const errorFechaFin = ref('')

// Validación general del formulario
const formValido = ref(false)

// Formatea objeto Date a yyyy-MM-dd para enviar al backend
function formatDate(date) {
  if (!(date instanceof Date)) return null
  return date.toISOString().split('T')[0]
}

// Validar fechas y actualizar errores y estado del formulario
function validarFechas() {
  errorFechaInicio.value = ''
  errorFechaFin.value = ''

  if (!fechaInicio.value) {
    errorFechaInicio.value = 'La fecha de inicio es obligatoria.'
  }
  if (!fechaFin.value) {
    errorFechaFin.value = 'La fecha de fin es obligatoria.'
  }

  if (fechaInicio.value instanceof Date && fechaFin.value instanceof Date) {
    const inicio = fechaInicio.value.getTime()
    const fin = fechaFin.value.getTime()

    if (fin < inicio) {
      errorFechaFin.value = 'La fecha de fin no puede ser anterior a la fecha de inicio.'
    }
  }

  console.log('Fecha Inicio:', fechaInicio.value)
  console.log('Fecha Fin:', fechaFin.value)

  formValido.value =
      !errorFechaInicio.value &&
      !errorFechaFin.value &&
      fechaInicio.value &&
      fechaFin.value
}

// Calcular la fecha mínima para la fecha de fin
const minFechaFin = computed(() => {
  if (!(fechaInicio.value instanceof Date)) return hoy
  return formatDate(fechaInicio.value)
})

// Observar cambios en fechas para validar en tiempo real
watch([fechaInicio, fechaFin], validarFechas, { immediate: true })

// Cargar datos al montar
onMounted(async () => {
  try {
    const camionRes = await api.get('/api/camiones/marca-modelo', {
      params: { marca: marca.value, modelo: modelo.value }
    })
    camion.value = camionRes.data

    const usuarioRes = await api.get(`/api/usuarios/usuario/${apodoUsuario.value}`)
    usuario.value = usuarioRes.data[0]
  } catch (err) {
    alert('Error cargando datos: ' + (err.response?.data?.message || err.message))
  }
})

// Enviar formulario
async function crearAlquiler() {
  validarFechas()
  if (!formValido.value) {
    alert('Por favor, corrige los errores en las fechas antes de enviar.')
    return
  }

  try {
    await api.post('/api/alquileres/realizar', null, {
      params: {
        apodoUsuario: apodoUsuario.value,
        camionId: camion.value.idCamion,
        fechaInicio: formatDate(fechaInicio.value),
        fechaFin: formatDate(fechaFin.value)
      }
    })

    alert('Alquiler creado con éxito. Espere a que un empleado se ponga en contacto con usted para confirmar su alquiler')
    router.push('/')
  } catch (error) {
    alert('Error al crear el alquiler: ' + (error.response?.data?.message || error.message))
  }
}
</script>


<style>
.error-message {
  color: red;
  font-size: 0.875rem;
  margin-top: 4px;
}
</style>
