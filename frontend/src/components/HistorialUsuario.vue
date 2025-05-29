<template>
  <v-card
      elevation="3"
      class="pa-4"
      style="max-height: 700px; overflow-y: auto;"
  >
    <v-tabs v-model="tabLocal" grow>
      <v-tab value="valoraciones">Valoraciones</v-tab>
      <v-tab value="alquileres">Alquileres</v-tab>
    </v-tabs>

    <v-window v-model="tabLocal">
      <v-window-item value="valoraciones">
        <TabValoraciones
            :valoraciones="valoraciones"
            :base-url="baseUrl"
        />
      </v-window-item>

      <v-window-item value="alquileres">
        <TabAlquileres
            :alquileres="alquileres"
            :base-url="baseUrl"
            @cambiar-estado="$emit('cambiar-estado', $event.idAlquiler, $event.nuevoEstado, $event.alquiler)"
        />
      </v-window-item>
    </v-window>
  </v-card>
</template>

<script>
import TabValoraciones from './TabValoraciones.vue';
import TabAlquileres from './TabAlquileres.vue';

export default {
  name: 'HistorialUsuario',

  components: {
    TabValoraciones,
    TabAlquileres
  },

  props: {
    valoraciones: Array,
    alquileres: Array,
    baseUrl: String,
    tabActivo: String,
    usuario: Object
  },

  emits: ['update-tab', 'cambiar-estado'],

  data() {
    return {
      tabLocal: this.tabActivo
    }
  },

  watch: {
    tabActivo(newVal) {
      this.tabLocal = newVal;
    },

    tabLocal(newVal) {
      this.$emit('update-tab', newVal);
    }
  }
}
</script>