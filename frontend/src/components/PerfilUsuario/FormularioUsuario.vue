<template>
  <v-row>
    <v-col cols="12" md="12">
      <v-form ref="form" v-model="formValidoLocal" lazy-validation>
        <v-row>
          <v-col cols="12" md="6">
            <v-text-field
                v-model="usuarioLocal.nombre"
                label="Nombre"
                required
                @input="validarCampo('nombre')"
                @blur="validarCampoVacio('nombre')"
                :class="{
                  'input-error': errores.nombre,
                  'input-valid': !errores.nombre && usuarioLocal.nombre
                }"
                :error-messages="errores.nombre ? [errores.nombre] : []"
                outlined
                dense
                clearable
            />

            <v-text-field
                v-model="usuarioLocal.apellido"
                label="Apellidos"
                required
                @input="validarCampo('apellido')"
                @blur="validarCampoVacio('apellido')"
                :class="{
                  'input-error': errores.apellido,
                  'input-valid': !errores.apellido && usuarioLocal.apellido
                }"
                :error-messages="errores.apellido ? [errores.apellido] : []"
                outlined
                dense
                clearable
            />

            <v-text-field
                v-model="usuarioLocal.email"
                label="Email"
                type="email"
                required
                @input="validarCampo('email')"
                :class="{
                  'input-error': errores.email,
                  'input-valid': !errores.email && usuarioLocal.email
                }"
                :error-messages="errores.email ? [errores.email] : []"
                outlined
                dense
                clearable
            />
          </v-col>

          <v-col cols="12" md="6">
            <v-text-field
                v-model="usuarioLocal.apodo"
                label="Apodo"
                required
                @input="validarCampo('apodo')"
                :class="{
                  'input-error': errores.apodo,
                  'input-valid': !errores.apodo && usuarioLocal.apodo
                }"
                :error-messages="errores.apodo ? [errores.apodo] : []"
                outlined
                dense
                clearable
            />

            <v-text-field
                v-model="usuarioLocal.telefono"
                label="Teléfono"
                required
                @input="validarCampo('telefono')"
                :class="{
                  'input-error': errores.telefono,
                  'input-valid': !errores.telefono && usuarioLocal.telefono
                }"
                :error-messages="errores.telefono ? [errores.telefono] : []"
                outlined
                dense
                clearable
            />

            <v-select
                v-if="esAdmin"
                v-model="usuarioLocal.rol"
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
            :disabled="!formValidoLocal || Object.keys(errores).length > 0"
            @click="$emit('guardar-cambios')"
        >
          Guardar Cambios
        </v-btn>

        <v-btn
            color="secondary"
            class="mt-4"
            @click="$emit('cancelar')"
        >
          Cancelar
        </v-btn>
      </v-form>
    </v-col>
  </v-row>
</template>

<script>

export default {
  name: 'FormularioUsuario',

  emits: [
    'update-usuario',
    'validar-campo',
    'validar-campo-vacio',
    'guardar-cambios',
    'cancelar'
  ],

  props: {
    usuario: Object,
    formValido: Boolean,
    roles: Array,
    errores: Object,
    rolActual: String
  },

  data() {
    return {
      usuarioLocal: { ...this.usuario },
      formValidoLocal: false
    };
  },

  watch: {

    usuario(newVal, oldVal) {
      // Evita sobrescribir cuando estamos editando
      if (JSON.stringify(newVal) !== JSON.stringify(this.usuarioLocal)) {
        this.usuarioLocal = { ...newVal };
      }
    },

    usuarioLocal: {
      handler(newVal) {
        this.$emit('update-usuario', newVal);
      },
      deep: true
    },

    formValidoLocal(val) {
      this.$emit('update:formValido', val);
    }
  },

  computed: {
    esAdmin() {
      return this.rolActual === 'ADMINISTRADOR';
    }
  },

  methods: {
    validarCampo(campo) {
      this.$emit('validar-campo', campo);
    },

    validarCampoVacio(campo) {
      this.$emit('validar-campo-vacio', campo);
    }
  }
}
</script>

<style scoped>
.input-error .v-input__control {
  border-color: red !important;
}

.input-valid .v-input__control {
  border-color: green !important;
}
</style>