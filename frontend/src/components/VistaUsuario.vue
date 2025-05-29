<template>
  <div>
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
        <v-btn color="primary" @click="$emit('editar')">Editar</v-btn>
      </v-col>
      <v-col cols="auto">
        <v-btn color="info" @click="$emit('toggle-historial')">
          Ver Historial
        </v-btn>
      </v-col>
    </v-row>
  </div>
</template>

<script>
export default {
  name: 'VistaUsuario',

  props: {
    usuario: {
      type: Object,
      required: true
    }
  },

  emits: ['editar', 'toggle-historial']
}
</script>