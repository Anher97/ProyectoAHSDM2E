<template>
  <v-container fluid class="py-10">
    <v-row justify="center" align="start" no-gutters>
      <!-- Columna Perfil Usuario -->
      <v-col cols="12" md="7" lg="7">
        <v-sheet elevation="4" rounded class="pa-6" v-if="usuario">
          <h2 class="text-h5 mb-6">Perfil de Usuario</h2>

          <!-- Modo lectura -->
          <template v-if="!modoEdicion">
            <v-row>
              <!-- Columna 1 -->
              <v-col cols="12" md="6">
                <v-card variant="tonal" class="mb-4">
                  <v-card-title class="text-subtitle-1 font-weight-bold">Datos personales</v-card-title>
                  <v-divider/>
                  <v-card-text>
                    <v-icon size="20" class="me-2">mdi-account</v-icon>
                    <strong>Nombre:</strong> {{ usuario.nombre }}<br/>
                    <v-icon size="20" class="me-2">mdi-account-outline</v-icon>
                    <strong>Apellidos:</strong> {{ usuario.apellido }}<br/>
                    <v-icon size="20" class="me-2">mdi-email</v-icon>
                    <strong>Email:</strong> {{ usuario.email }}
                  </v-card-text>
                </v-card>
              </v-col>

              <!-- Columna 2 -->
              <v-col cols="12" md="6">
                <v-card variant="tonal" class="mb-4">
                  <v-card-title class="text-subtitle-1 font-weight-bold">Información adicional</v-card-title>
                  <v-divider/>
                  <v-card-text>
                    <v-icon size="20" class="me-2">mdi-account-circle</v-icon>
                    <strong>Apodo:</strong> {{ usuario.apodo }}<br/>
                    <v-icon size="20" class="me-2">mdi-phone</v-icon>
                    <strong>Teléfono:</strong> {{ usuario.telefono }}<br/>
                    <v-icon size="20" class="me-2">mdi-account-badge</v-icon>
                    <strong>Rol:</strong> {{ usuario.rol }}<br/>
                    <v-icon size="20" class="me-2">mdi-check-circle</v-icon>
                    <strong>Estado:</strong>
                    <v-chip
                        :color="usuario.borrado ? 'red-darken-1' : 'green-darken-1'"
                        text-color="white"
                        size="small"
                        class="ml-2"
                        prepend-icon="mdi-circle"
                    >
                      {{ usuario.borrado ? 'Inactivo' : 'Activo' }}
                    </v-chip>
                  </v-card-text>
                </v-card>
              </v-col>
            </v-row>

            <v-row class="mt-4" justify="end">
              <v-col cols="auto">
                <v-btn color="primary" @click="modoEdicion = true">Editar</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn color="info" @click="mostrarHistorial = !mostrarHistorial">
                  {{ mostrarHistorial ? 'Ocultar Historial' : 'Ver Historial' }}
                </v-btn>
              </v-col>
            </v-row>
          </template>

          <!-- Modo edición -->
          <v-row v-else>
            <!-- Columna del formulario -->
            <v-col cols="12" md="12">
              <v-form ref="form" v-model="formValido" lazy-validation>
                <v-row>
                  <v-col cols="12" md="6">
                    <v-text-field
                        v-model="usuario.nombre"
                        label="Nombre"
                        required
                        @input="validarCampo('nombre')"
                        @blur="validarCampoVacio('nombre')"
                        :class="{
            'input-error': errores.nombre,
            'input-valid': !errores.nombre && usuario.nombre
          }"
                        :error-messages="errores.nombre ? [errores.nombre] : []"
                        outlined
                        dense
                        clearable
                    />

                    <v-text-field
                        v-model="usuario.apellido"
                        label="Apellidos"
                        required
                        @input="validarCampo('apellido')"
                        @blur="validarCampoVacio('apellido')"
                        :class="{
            'input-error': errores.apellido,
            'input-valid': !errores.apellido && usuario.apellido
          }"
                        :error-messages="errores.apellido ? [errores.apellido] : []"
                        outlined
                        dense
                        clearable
                    />

                    <v-text-field
                        v-model="usuario.email"
                        label="Email"
                        type="email"
                        required
                        @input="validarCampo('email')"
                        :class="{
            'input-error': errores.email,
            'input-valid': !errores.email && usuario.email
          }"
                        :error-messages="errores.email ? [errores.email] : []"
                        outlined
                        dense
                        clearable
                    />
                  </v-col>

                  <v-col cols="12" md="6">
                    <v-text-field
                        v-model="usuario.apodo"
                        label="Apodo"
                        required
                        @input="validarCampo('apodo')"
                        :class="{
            'input-error': errores.apodo,
            'input-valid': !errores.apodo && usuario.apodo
          }"
                        :error-messages="errores.apodo ? [errores.apodo] : []"
                        outlined
                        dense
                        clearable
                    />

                    <v-text-field
                        v-model="usuario.telefono"
                        label="Teléfono"
                        required
                        @input="validarCampo('telefono')"
                        :class="{
            'input-error': errores.telefono,
            'input-valid': !errores.telefono && usuario.telefono
          }"
                        :error-messages="errores.telefono ? [errores.telefono] : []"
                        outlined
                        dense
                        clearable
                    />

                    <v-select
                        v-model="usuario.rol"
                        :items="roles"
                        label="Rol"
                        required
                        :rules="[v => !!v || 'Rol es requerido']"
                        outlined
                        dense
                    />
                  </v-col>
                </v-row>

                <v-btn
                    color="primary"
                    class="mt-4 mr-2"
                    :disabled="!formValido || Object.keys(errores).length > 0"
                    @click="guardarCambios"
                >
                  Guardar Cambios
                </v-btn>

                <v-btn
                    color="secondary"
                    class="mt-4"
                    @click="cancelarEdicion"
                >
                  Cancelar
                </v-btn>
              </v-form>

            </v-col>


          </v-row>

          <v-alert
              type="error"
              v-if="error && Object.keys(errores).length === 0"
              class="mt-4"
              border="start"
              variant="tonal"
              color="red"
          >
            {{ error }}
          </v-alert>


          <v-alert
              type="success"
              v-if="mensaje"
              class="mt-4"
              border="start"
              variant="tonal"
              color="green"
          >
            {{ mensaje }}
          </v-alert>

          <v-alert
              type="error"
              v-if="error"
              class="mt-4"
              border="start"
              variant="tonal"
              color="red"
          >
            {{ error }}
          </v-alert>

        </v-sheet>

        <v-alert
            v-if="cargandoUsuario"
            type="info"
            border="start"
            variant="tonal"
            color="blue"
        >
          Cargando datos de usuario...
        </v-alert>
      </v-col>

      <!-- Columna Historial -->
      <v-col cols="12" md="5" lg="5">
        <v-card
            elevation="3"
            class="pa-4"
            v-if="mostrarHistorial"
            style="max-height: 700px; overflow-y: auto;"
        >
          <v-tabs v-model="tabActivo" grow>
            <v-tab value="valoraciones">Valoraciones</v-tab>
            <v-tab value="alquileres">Alquileres</v-tab>
          </v-tabs>

          <v-window v-model="tabActivo">
            <v-window-item value="valoraciones">
              <v-list>
                <v-list-item v-for="valoracion in valoraciones" :key="valoracion.idValoracion" class="mb-4">
                  <div class="bordered-list-item">
                    <v-list-item-avatar size="80">
                      <v-img :src="`${baseUrl}/${valoracion.camion.imagen}`" alt="Camión"/>
                    </v-list-item-avatar>
                    <v-list-item-content>
                      <v-list-item-title>
                        <strong>Camión:</strong> {{ valoracion.camion.marca }} {{ valoracion.camion.modelo }}
                        ({{ valoracion.camion.anio }})
                      </v-list-item-title>
                      <div class="mt-2">
                        <p><strong>Precio por día:</strong> {{ valoracion.camion.precioPorDia }} €</p>
                        <p><strong>Descripción:</strong> {{ valoracion.camion.descripcion }}</p>
                        <p><strong>Puntuación:</strong> {{ valoracion.puntuacion }}/5</p>
                        <p><strong>Comentario:</strong> {{ valoracion.comentario }}</p>
                      </div>
                    </v-list-item-content>
                  </div>
                </v-list-item>
                <v-divider v-if="valoraciones.length"/>
              </v-list>
              <v-alert v-if="!valoraciones.length" type="info">No hay valoraciones registradas.</v-alert>
            </v-window-item>

            <v-window-item value="alquileres">
              <v-list>
                <v-list-item v-for="alquiler in alquileres" :key="alquiler.idAlquiler" class="mb-4">
                  <div class="bordered-list-item">
                    <v-list-item-avatar size="80">
                      <v-img :src="`${baseUrl}/${alquiler.camion.imagen}`" alt="Camión"/>
                    </v-list-item-avatar>
                    <v-list-item-content>
                      <v-list-item-title>
                        <strong>Camión:</strong> {{ alquiler.camion.marca }} {{ alquiler.camion.modelo }}
                        ({{ alquiler.camion.anio }})
                      </v-list-item-title>
                      <div class="mt-2">
                        <p><strong>Fecha inicio:</strong> {{ alquiler.fechaInicio }}</p>
                        <p><strong>Fecha fin:</strong> {{ alquiler.fechaFin }}</p>
                        <p>
                          <strong>Estado:</strong>
                          <span
                              :style="{
                            backgroundColor: estadoColor(alquiler.estado),
                            color: 'white',
                            padding: '4px 8px',
                            borderRadius: '4px'
                          }"
                          >
                          {{ alquiler.estado }}
                        </span>
                        </p>

                        <p><strong>Total pagado:</strong> {{ alquiler.total }} €</p>
                        <p><strong>Descripción:</strong> {{ alquiler.camion.descripcion }}</p>
                      </div>
                      <v-row v-if="alquiler.estado === 'CONFIRMADO'" class="mt-2" dense>
                        <v-col cols="6">
                          <v-btn
                              color="red"
                              block
                              @click="cambiarEstado(alquiler.idAlquiler, 'CANCELADO', alquiler)"
                          >
                            Cancelar alquiler
                          </v-btn>
                        </v-col>
                        <v-col cols="6">
                          <v-btn
                              color="blue"
                              block
                              @click="cambiarEstado(alquiler.idAlquiler, 'FINALIZADO', alquiler)"
                          >
                            Finalizar alquiler
                          </v-btn>
                        </v-col>
                      </v-row>
                    </v-list-item-content>
                  </div>
                </v-list-item>
                <v-divider v-if="alquileres.length"/>
              </v-list>
              <v-alert v-if="!alquileres.length" type="info">No hay alquileres registrados.</v-alert>
            </v-window-item>
          </v-window>
        </v-card>
        <v-card v-if="Object.keys(errores).length > 0" class="pa-4" color="red-lighten-5">
          <v-card-title class="text-h6 text-red-darken-2">
            <v-icon class="me-2">mdi-alert-circle</v-icon>
            Errores de validación
          </v-card-title>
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
          </v-list>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
  <v-snackbar v-model="snackbarValoracion" :timeout="4000" color="blue" top>
    {{ snackbarMensajeValoracion }}
  </v-snackbar>
</template>

<script>
import api from '../http';
import {debounce} from 'lodash';

const errorMensajes = {
  apodo: 'El apodo es obligatorio',
  nombre: 'El nombre es obligatorio',
  apellido: 'El apellido es obligatorio',
  email: 'El correo electrónico es obligatorio',
  telefono: 'El teléfono es obligatorio'
};

export default {
  data() {
    return {
      usuario: null,
      usuarioOriginal: null, // Para restaurar si se cancela
      formValido: false,
      mensaje: '',
      error: '',
      modoEdicion: false,
      roles: ['CLIENTE', 'EMPLEADO', 'ADMINISTRADOR'],
      mostrarHistorial: false,
      valoraciones: [],
      alquileres: [],
      baseUrl: 'http://localhost:8080/img/camiones',
      tabActivo: 'valoraciones',
      cargandoUsuario: true,
      errores: {}, // Para errores de validación en tiempo real
      validando: {
        apodo: false,
        nombre: false,
        apellido: false,
        email: false,
        telefono: false
      },
      snackbarValoracion: false,
      snackbarMensajeValoracion: '',
    };
  },

  async mounted() {
    this.cargandoUsuario = true;

    try {
      const token = localStorage.getItem('token');

      if (!token) {
        this.error = 'No autenticado';
        this.$router.push('/login');
        return;
      }

      let apodo = this.$route.params.apodo;
      if (!apodo) {
        const payloadBase64 = token.split('.')[1];
        const payloadJson = atob(payloadBase64);
        const payload = JSON.parse(payloadJson);
        apodo = payload.apodo || payload.sub;
      }

      if (!apodo) {
        this.error = 'No se encontró apodo del usuario.';
        return;
      }

      const res = await api.get(`/api/usuarios/usuario/${apodo}`, {
        headers: {
          Authorization: `Bearer ${token}`
        }
      });

      const usuario = Array.isArray(res.data) ? res.data[0] : res.data;
      this.usuario = usuario;
      this.usuarioOriginal = {...usuario}; // copia para restaurar
    } catch (e) {
      this.error = 'No se pudo cargar el usuario.';
      if (e.response && e.response.status === 401) {
        this.$router.push('/login');
      }
    } finally {
      this.cargandoUsuario = false;
    }
  },

  watch: {
    mostrarHistorial(nuevo) {
      if (nuevo && this.usuario?.idUsuario) {
        this.cargarValoraciones();
        this.cargarAlquileres();
      }
    },

    modoEdicion(nuevo) {
      if (nuevo) {
        // Limpiar errores al entrar en modo edición
        this.mostrarHistorial = false;
        this.errores = {};
      }
    }
  },

  methods: {
    // Validación con debounce (llamada al backend)
    validacionDebounced: debounce(async function (campo) {
      if (!this.usuario[campo] || this.usuario[campo].trim() === '') {
        this.errores[campo] = errorMensajes[campo];
        this.errores = {...this.errores};
        return;
      }

      this.validando[campo] = true;

      try {
        const campoAValidar = {};
        campoAValidar[campo] = this.usuario[campo];

        const token = localStorage.getItem('token');
        await api.post('/api/usuarios/validar-campo', campoAValidar, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        });

        if (this.errores[campo]) {
          delete this.errores[campo];
          this.errores = {...this.errores};
        }
      } catch (error) {
        if (
            error.response &&
            error.response.status === 400 &&
            typeof error.response.data === 'object'
        ) {
          if (error.response.data[campo]) {
            this.errores[campo] = error.response.data[campo];
            this.errores = {...this.errores};
          }
        }
      } finally {
        this.validando[campo] = false;
      }
    }, 300),

    validarCampo(campo) {
      const valor = this.usuario[campo];

      if (!valor || valor.trim() === '') {
        this.errores[campo] = errorMensajes[campo];
        this.errores = {...this.errores};
        return; // Evita hacer la validación remota si el campo está vacío
      }

      // Llamada al backend (validación remota)
      this.validacionDebounced(campo);
    },

    validarCampoVacio(campo) {
      if (!this.usuario[campo] || this.usuario[campo].trim() === '') {
        this.errores[campo] = errorMensajes[campo];
      } else {
        delete this.errores[campo];
      }
      this.errores = {...this.errores};
    },

    guardarCambios() {
      if (!this.usuario?.idUsuario) {
        this.error = 'ID de usuario no disponible.';
        return;
      }

      this.mensaje = '';
      this.error = '';
      this.errores = {};

      const usuarioParaActualizar = {...this.usuario};
      delete usuarioParaActualizar.password;

      const token = localStorage.getItem('token');

      api.put(`/api/usuarios/${this.usuario.idUsuario}`, usuarioParaActualizar, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      })
          .then(() => {
            this.mensaje = 'Usuario actualizado correctamente.';
            this.error = '';
            this.errores = {}; // Limpiar errores de validación
            this.usuarioOriginal = {...this.usuario};
            this.modoEdicion = false;
          })
          .catch((err) => {
            const data = err.response?.data;

            this.mensaje = '';
            this.error = '';

            if (!data) {
              this.error = 'Error al actualizar el usuario.';
              return;
            }

            if (typeof data === 'object' && !Array.isArray(data)) {
              // Vaciar errores anteriores
              this.errores = {};

              // Asignar errores de backend a errores para inputs
              for (const [campo, mensaje] of Object.entries(data)) {
                if (campo !== 'message') {
                  this.$set(this.errores, campo, mensaje);
                }
              }

              // Mensaje general (solo si no hay errores por campo)
              if (data.message && Object.keys(this.errores).length === 0) {
                this.error = data.message;
              }
            } else {
              this.error = 'Error al actualizar el usuario.';
            }
          });
    },
    cambiarEstado(idAlquiler, nuevoEstado, alquiler) {
      api
          .put(`/api/alquileres/${idAlquiler}/estado`, { nuevoEstado })
          .then(() => {
            alquiler.estado = nuevoEstado;

            this.$nextTick(() => {
              if (
                  window.confirm(
                      '¿Quieres realizar una valoración para este camión ahora?'
                  )
              ) {
                this.$router.push({
                  name: 'crearValoracion',
                  query: {
                    marca: alquiler.camion.marca,
                    modelo: alquiler.camion.modelo,
                    apodo: this.usuario.apodo
                  }
                });
              } else {
                // Mostrar mensaje si dice que no
                this.snackbarMensajeValoracion = '¡Gracias de todos modos! Tu opinión sigue siendo valiosa.';
                this.snackbarValoracion = true;
              }
            });
          })
          .catch((error) => {
            console.error('Error al cambiar estado:', error);
            this.$emit('showError', 'No se pudo cambiar el estado.');
          });
    },



    estadoColor(estado) {
      switch (estado) {
        case 'PENDIENTE':
          return '#FFA500'; // naranja
        case 'CONFIRMADO':
          return '#4CAF50'; // verde
        case 'CANCELADO':
          return '#F44336'; // rojo
        case 'FINALIZADO':
          return '#2196F3'; // azul
        default:
          return '#9E9E9E'; // gris
      }
    },

    cancelarEdicion() {
      this.usuario = {...this.usuarioOriginal};
      this.modoEdicion = false;
      this.mensaje = '';
      this.error = '';
      this.errores = {}; // Limpiar errores de validación
    },

    async cargarValoraciones() {
      try {
        const res = await api.get(`/api/valoraciones/usuario/${this.usuario.idUsuario}`);
        this.valoraciones = res.data || [];
      } catch (err) {
        console.error('Error al cargar valoraciones', err);
        this.valoraciones = [];
      }
    },

    async cargarAlquileres() {
      try {
        const res = await api.get(`/api/alquileres/usuario/${this.usuario.idUsuario}`);
        this.alquileres = res.data || [];
      } catch (err) {
        console.error('Error al cargar alquileres', err);
        this.alquileres = [];
      }
    },
  }
}
</script>

<style scoped>
.bordered-list-item {
  border: 1px solid #ccc !important;
  border-radius: 6px !important;
  padding: 12px !important;
  margin-bottom: 16px !important;
  background-color: #fafafa !important;
}

/* Estilos para validación en tiempo real */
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
</style>