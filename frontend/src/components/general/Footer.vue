<template>
  <v-footer
      color="primary"
      dark
      class="footer"
  >
    <v-col class="text-center">
      <p>&copy; 2025 CamionFlex SL</p>
    </v-col>
  </v-footer>
</template>

<script>
export default {
  name: 'Footer',
}
</script>

<style scoped>
.footer {
  height: 60px;
  padding: 10px 0;
  box-sizing: border-box;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}
</style>
