<template>
  <v-container fluid class="py-10">
    <v-row justify="center">
      <v-col cols="12" md="8" lg="6">
        <v-sheet elevation="4" rounded class="pa-6" v-if="usuario">
          <h2 class="text-h5 mb-6">Perfil de Usuario</h2>

          <!-- Modo lectura -->
          <template v-if="!modoEdicion">
            <v-list lines="two" density="comfortable">
              <v-list-item>
                <v-list-item-title>Nombre</v-list-item-title>
                <v-list-item-subtitle>{{ usuario.nombre }}</v-list-item-subtitle>
              </v-list-item>

              <v-list-item>
                <v-list-item-title>Apellidos</v-list-item-title>
                <v-list-item-subtitle>{{ usuario.apellido }}</v-list-item-subtitle>
              </v-list-item>

              <v-list-item>
                <v-list-item-title>Email</v-list-item-title>
                <v-list-item-subtitle>{{ usuario.email }}</v-list-item-subtitle>
              </v-list-item>

              <v-list-item>
                <v-list-item-title>Apodo</v-list-item-title>
                <v-list-item-subtitle>{{ usuario.apodo }}</v-list-item-subtitle>
              </v-list-item>

              <v-list-item>
                <v-list-item-title>Teléfono</v-list-item-title>
                <v-list-item-subtitle>{{ usuario.telefono }}</v-list-item-subtitle>
              </v-list-item>

              <v-list-item>
                <v-list-item-title>Rol</v-list-item-title>
                <v-list-item-subtitle>{{ usuario.rol }}</v-list-item-subtitle>
              </v-list-item>

              <v-list-item>
                <v-list-item-title>Estado</v-list-item-title>
                <v-list-item-subtitle>
                  <v-chip :color="usuario.borrado ? 'red' : 'green'" dark>
                    {{ usuario.borrado ? 'Inactivo' : 'Activo' }}
                  </v-chip>
                </v-list-item-subtitle>
              </v-list-item>
            </v-list>

            <v-btn
                color="primary"
                class="mt-4"
                @click="modoEdicion = true"
            >
              Editar
            </v-btn>
          </template>

          <!-- Modo edición -->
          <v-form v-else ref="form" v-model="formValido">
            <v-text-field v-model="usuario.nombre" label="Nombre" required />
            <v-text-field v-model="usuario.apellido" label="Apellidos" required />
            <v-text-field v-model="usuario.email" label="Email" type="email" required />
            <v-text-field v-model="usuario.apodo" label="Apodo" required />
            <v-text-field v-model="usuario.telefono" label="Teléfono" required />
            <v-select
                v-model="usuario.rol"
                :items="roles"
                label="Rol"
                required
            />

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
            type="info"
            v-else
            border="start"
            variant="tonal"
            color="blue"
        >
          Cargando datos de usuario...
        </v-alert>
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
      roles: ['CLIENTE', 'EMPLEADO', 'ADMINISTRADOR']
    };
  },
  async mounted() {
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
      this.usuarioOriginal = { ...usuario }; // copia para restaurar
    } catch (e) {
      this.error = 'No se pudo cargar el usuario.';
      if (e.response && e.response.status === 401) {
        this.$router.push('/login');
      }
    }
  },
  methods: {
    guardarCambios() {
      if (!this.usuario?.idUsuario) {
        this.error = 'ID de usuario no disponible.';
        return;
      }

      // Crear copia para no enviar password accidentalmente
      const usuarioParaActualizar = { ...this.usuario };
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
            this.usuarioOriginal = { ...this.usuario };
            this.modoEdicion = false;
          })
          .catch(err => {
            this.error = err.response?.data?.message || 'Error al actualizar el usuario.';
            this.mensaje = '';
          });
    },
    cancelarEdicion() {
      this.usuario = { ...this.usuarioOriginal };
      this.modoEdicion = false;
      this.mensaje = '';
      this.error = '';
    }
  }
};
</script>
