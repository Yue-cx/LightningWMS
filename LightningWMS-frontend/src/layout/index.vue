<template>
  <div class="layout-shell">
    <AppSidebar />
    <div class="layout-main">
      <AppHeader />
      <AppMain />
    </div>
  </div>
</template>

<script>
import AppHeader from "./components/AppHeader.vue";
import AppMain from "./components/AppMain.vue";
import AppSidebar from "./components/AppSidebar.vue";

export default {
  name: "Layout",
  components: {
    AppHeader,
    AppMain,
    AppSidebar
  }
};
</script>

<style scoped>
.layout-shell {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #eff6ff 0%, #f8fafc 100%);
}

.layout-main {
  display: flex;
  flex: 1;
  flex-direction: column;
  height: 100vh;
  min-width: 0;
  overflow: hidden;
}
</style>
