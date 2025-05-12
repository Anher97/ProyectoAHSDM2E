<template>
  <v-container fluid>
    <v-row>
      <v-col
          v-for="camion in camiones"
          :key="camion.idCamion"
          cols="12"
          md="4"

      >
        <v-card
            @click="verDetalle(camion)"
            class="hoverable d-flex flex-column h-100"
        >
          <v-img
              :src="`http://localhost:8080/img/camiones/${camion.imagen}`"
              height="200px"
              cover
              class="bordered-img"
          ></v-img>

          <v-card-title class="text-wrap">
            {{ camion.marca }} - {{ camion.modelo }}
          </v-card-title>

          <v-card-subtitle>
            Año: {{ camion.anio }} <br />
            Precio/día: ${{ camion.precioPorDia }}
          </v-card-subtitle>

          <v-card-text class="mt-auto">
            {{ camion.descripcion }}
            <div>
              Disponibilidad:
              <v-icon color="green" v-if="camion.disponibilidad">mdi-check</v-icon>
              <v-icon color="red" v-else>mdi-close</v-icon>
            </div>
          </v-card-text>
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
      camiones: [],
    };
  },
  mounted() {
    api
        .get('/api/camiones')
        .then((response) => {
          this.camiones = response.data;
        })
        .catch((error) => {
          console.error('Error fetching camiones:', error);
        });
  },
  methods: {
    verDetalle(camion) {
      this.$router.push({
        name: 'DetalleCamion',
        params: {
          marca: encodeURIComponent(camion.marca),
          modelo: encodeURIComponent(camion.modelo),
        },
      });
    },
  },
};
</script>

<style scoped>
.bordered-img {
  border: 2px solid #ccc;
  border-radius: 4px;
}

/* Asegura que las columnas sean de igual altura */
.v-col {
  display: flex;
}

.v-card {
  flex-grow: 1;
}
</style>
