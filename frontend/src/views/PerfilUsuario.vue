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
                  <v-divider />
                  <v-card-text>
                    <v-icon size="20" class="me-2">mdi-account</v-icon><strong>Nombre:</strong> {{ usuario.nombre }}<br />
                    <v-icon size="20" class="me-2">mdi-account-outline</v-icon><strong>Apellidos:</strong> {{ usuario.apellido }}<br />
                    <v-icon size="20" class="me-2">mdi-email</v-icon><strong>Email:</strong> {{ usuario.email }}
                  </v-card-text>
                </v-card>
              </v-col>

              <!-- Columna 2 -->
              <v-col cols="12" md="6">
                <v-card variant="tonal" class="mb-4">
                  <v-card-title class="text-subtitle-1 font-weight-bold">Información adicional</v-card-title>
                  <v-divider />
                  <v-card-text>
                    <v-icon size="20" class="me-2">mdi-account-circle</v-icon><strong>Apodo:</strong> {{ usuario.apodo }}<br />
                    <v-icon size="20" class="me-2">mdi-phone</v-icon><strong>Teléfono:</strong> {{ usuario.telefono }}<br />
                    <v-icon size="20" class="me-2">mdi-account-badge</v-icon><strong>Rol:</strong> {{ usuario.rol }}<br />
                    <v-icon size="20" class="me-2">mdi-check-circle</v-icon><strong>Estado:</strong>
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
          <v-form v-else ref="form" v-model="formValido">
            <v-row>
              <v-col cols="12" md="6">
                <v-text-field v-model="usuario.nombre" label="Nombre" required />
                <v-text-field v-model="usuario.apellido" label="Apellidos" required />
                <v-text-field v-model="usuario.email" label="Email" type="email" required />
              </v-col>
              <v-col cols="12" md="6">
                <v-text-field v-model="usuario.apodo" label="Apodo" required />
                <v-text-field v-model="usuario.telefono" label="Teléfono" required />
                <v-select
                    v-model="usuario.rol"
                    :items="roles"
                    label="Rol"
                    required
                />
              </v-col>
            </v-row>

            <v-btn
                color="primary"
                class="mt-4 mr-2"
                :disabled="!formValido"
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
                    <v-img :src="`${baseUrl}/${valoracion.camion.imagen}`" alt="Camión" />
                  </v-list-item-avatar>
                  <v-list-item-content>
                    <v-list-item-title>
                      <strong>Camión:</strong> {{ valoracion.camion.marca }} {{ valoracion.camion.modelo }} ({{ valoracion.camion.anio }})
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
                <v-divider v-if="valoraciones.length" />
              </v-list>
              <v-alert v-if="!valoraciones.length" type="info">No hay valoraciones registradas.</v-alert>
            </v-window-item>

            <v-window-item value="alquileres">
              <v-list>
                <v-list-item v-for="alquiler in alquileres" :key="alquiler.idAlquiler" class="mb-4">
                  <div class="bordered-list-item">
                  <v-list-item-avatar size="80">
                    <v-img :src="`${baseUrl}/${alquiler.camion.imagen}`" alt="Camión" />
                  </v-list-item-avatar>
                  <v-list-item-content>
                    <v-list-item-title>
                      <strong>Camión:</strong> {{ alquiler.camion.marca }} {{ alquiler.camion.modelo }} ({{ alquiler.camion.anio }})
                    </v-list-item-title>
                    <div class="mt-2">
                      <p><strong>Fecha inicio:</strong> {{ alquiler.fechaInicio }}</p>
                      <p><strong>Fecha fin:</strong> {{ alquiler.fechaFin }}</p>
                      <p><strong>Estado:</strong> {{ alquiler.estado }}</p>
                      <p><strong>Total pagado:</strong> {{ alquiler.total }} €</p>
                      <p><strong>Descripción:</strong> {{ alquiler.camion.descripcion }}</p>
                    </div>
                  </v-list-item-content>
                  </div>
                </v-list-item>
                <v-divider v-if="alquileres.length" />
              </v-list>
              <v-alert v-if="!alquileres.length" type="info">No hay alquileres registrados.</v-alert>
            </v-window-item>
          </v-window>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script>
import api from '../http';

export default {
  data() {
    return {
      usuario: null,
      usuarioOriginal: null, // Para restaurar si se cancela
      formValido: true,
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
    }
  },
  methods: {
    guardarCambios() {
      if (!this.usuario?.idUsuario) {
        this.error = 'ID de usuario no disponible.';
        return;
      }

      const usuarioParaActualizar = {...this.usuario};
      delete usuarioParaActualizar.password; // elimina si existiera
      const token = localStorage.getItem('token');

      api.put(`/api/usuarios/${this.usuario.idUsuario}`, usuarioParaActualizar, {
        headers: {
          Authorization: `Bearer ${token}`
        }
      })
          .then(() => {
            this.mensaje = 'Usuario actualizado correctamente.';
            this.error = '';
            this.usuarioOriginal = {...this.usuario};
            this.modoEdicion = false;
          })
          .catch(err => {
            this.error = err.response?.data?.message || 'Error al actualizar el usuario.';
            this.mensaje = '';
          });
    },
    cancelarEdicion() {
      this.usuario = {...this.usuarioOriginal};
      this.modoEdicion = false;
      this.mensaje = '';
      this.error = '';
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
    }
  }
}
</script>
<style>
.bordered-list-item {
  border: 1px solid #ccc !important;
  border-radius: 6px !important;
  padding: 12px !important;
  margin-bottom: 16px !important;
  background-color: #fafafa !important;
}
</style>
