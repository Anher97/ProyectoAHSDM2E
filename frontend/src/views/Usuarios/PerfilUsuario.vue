<template>
  <v-container fluid class="py-10">
    <v-row justify="center" align="start" no-gutters>
      <!-- Columna Perfil Usuario -->
      <v-col cols="12" md="7" lg="7">
        <DatosUsuario
            :usuario="usuario"
            :usuario-original="usuarioOriginal"
            :modo-edicion="modoEdicion"
            v-model:formValido="formValido"
            :roles="roles"
            :errores="errores"
            :validando="validando"
            :mensaje="mensaje"
            :error="error"
            :rol-actual="rolActual"
            :cargando-usuario="cargandoUsuario"
            @toggle-edicion="modoEdicion = $event"
            @toggle-historial="mostrarHistorial = !mostrarHistorial"
            @validar-campo="validarCampo"
            @validar-campo-vacio="validarCampoVacio"
            @guardar-cambios="guardarCambios"
            @cancelar-edicion="cancelarEdicion"
            @update-usuario="usuario = $event"
        />
      </v-col>

      <!-- Columna Historial -->
      <v-col cols="12" md="5" lg="5">
        <HistorialUsuario
            v-if="mostrarHistorial"
            :valoraciones="valoraciones"
            :alquileres="alquileres"
            :base-url="baseUrl"
            :tab-activo="tabActivo"
            :usuario="usuario"
            @update-tab="tabActivo = $event"
            @cambiar-estado="cambiarEstado"
        />

        <ErroresValidacion
            v-if="Object.keys(errores).length > 0"
            :errores="errores"
        />
      </v-col>
    </v-row>

    <v-snackbar
        v-model="snackbarValoracion"
        :timeout="4000"
        color="blue"
        top>
      {{ snackbarMensajeValoracion }}
    </v-snackbar>
    <v-snackbar
        v-model="snackbarUsuarioActualizado"
        :timeout="3000"
        color="success"
        top
        elevation="6"
    >
      {{ snackbarMensajeUsuario }}
    </v-snackbar>
  </v-container>
</template>

<script>
import api from '../../http.js';
import {debounce} from 'lodash';
import DatosUsuario from "@/components/PerfilUsuario/DatosUsuario.vue";
import HistorialUsuario from '@/components/PerfilUsuario/HistorialUsuario.vue';
import ErroresValidacion from '@/components/PerfilUsuario/ErroresValidacion.vue';

const errorMensajes = {
  apodo: 'El apodo es obligatorio',
  nombre: 'El nombre es obligatorio',
  apellido: 'El apellido es obligatorio',
  email: 'El correo electrónico es obligatorio',
  telefono: 'El teléfono es obligatorio'
};

export default {
  components: {
    DatosUsuario,
    HistorialUsuario,
    ErroresValidacion
  },

  data() {
    return {
      usuario: null,
      usuarioOriginal: null,
      rolActual: '',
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
      errores: {},
      validando: {
        apodo: false,
        nombre: false,
        apellido: false,
        email: false,
        telefono: false
      },
      snackbarValoracion: false,
      snackbarMensajeValoracion: '',
      snackbarUsuarioActualizado: false,
      snackbarMensajeUsuario: '',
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

      // ✅ Siempre extrae el rol del token
      const payloadBase64 = token.split('.')[1];
      const payloadJson = atob(payloadBase64);
      const payload = JSON.parse(payloadJson);
      this.rolActual = payload.rol || '';

      // Luego puedes decidir el apodo
      let apodo = this.$route.params.apodo;
      if (!apodo) {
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
      this.usuarioOriginal = {...usuario};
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
        this.mostrarHistorial = false;
        this.errores = {};
      }
    }
  },

  methods: {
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
        return;
      }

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
            this.snackbarMensajeUsuario = 'Usuario actualizado correctamente.';
            this.snackbarUsuarioActualizado = true;
            this.error = '';
            this.errores = {};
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
              this.errores = {};

              for (const [campo, mensaje] of Object.entries(data)) {
                if (campo !== 'message') {
                  this.$set(this.errores, campo, mensaje);
                }
              }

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
          .put(`/api/alquileres/${idAlquiler}/estado`, {nuevoEstado})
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
                this.snackbarMensajeValoracion = '¡Gracias por utilizar nuestros servicios! ¡Esperamos volver a verle en el futuro!';
                this.snackbarValoracion = true;
              }
            });
          })
          .catch((error) => {
            console.error('Error al cambiar estado:', error);
            this.$emit('showError', 'No se pudo cambiar el estado.');
          });
    },

    cancelarEdicion() {
      this.usuario = {...this.usuarioOriginal};
      this.modoEdicion = false;
      this.mensaje = '';
      this.error = '';
      this.errores = {};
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