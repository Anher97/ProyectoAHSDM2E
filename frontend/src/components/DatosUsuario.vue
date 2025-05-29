<template>
  <div>
    <v-sheet elevation="4" rounded class="pa-6" v-if="usuario">
      <h2 class="text-h5 mb-6">Perfil de Usuario</h2>

      <!-- Modo lectura -->
      <VistaUsuario
          v-if="!modoEdicion"
          :usuario="usuario"
          @editar="$emit('toggle-edicion', true)"
          @toggle-historial="$emit('toggle-historial')"
      />

      <!-- Modo edición -->
      <FormularioUsuario
          v-else
          :usuario="usuario"
          :form-valido="formValido"
          :roles="roles"
          :errores="errores"
          :rol-actual="rolActual"
          @update-usuario="$emit('update-usuario', $event)"
          @validar-campo="$emit('validar-campo', $event)"
          @validar-campo-vacio="$emit('validar-campo-vacio', $event)"
          @guardar-cambios="$emit('guardar-cambios')"
          @cancelar="$emit('cancelar-edicion')"
      />

      <!-- Alertas -->
      <AlertasUsuario
          :error="error"
          :mensaje="mensaje"
          :errores="errores"
      />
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
  </div>
</template>

<script>
import VistaUsuario from './VistaUsuario.vue';
import FormularioUsuario from './FormularioUsuario.vue';
import AlertasUsuario from './AlertasUsuario.vue';

export default {
  name: 'DatosUsuario',

  components: {
    VistaUsuario,
    FormularioUsuario,
    AlertasUsuario
  },

  props: {
    usuario: Object,
    usuarioOriginal: Object,
    modoEdicion: Boolean,
    formValido: Boolean,
    roles: Array,
    errores: Object,
    validando: Object,
    mensaje: String,
    error: String,
    cargandoUsuario: Boolean,
    rolActual: String     // ← ¡AQUÍ!
  },


  emits: [
    'toggle-edicion',
    'toggle-historial',
    'update-usuario',
    'validar-campo',
    'validar-campo-vacio',
    'guardar-cambios',
    'cancelar-edicion'
  ]
}
</script>