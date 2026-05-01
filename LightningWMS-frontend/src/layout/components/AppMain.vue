<template>
  <main class="main">
    <router-view />
  </main>
</template>

<script>
export default {
  name: "AppMain"
};
</script>

<style scoped>
.main {
  flex: 1;
  min-width: 0;
  overflow: auto;
}
</style>
