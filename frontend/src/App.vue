
<script setup>
import Navbar from './components/Navbar.vue'
import './assets/style.css'
</script>

<template>
  <div class="app">
    <Navbar />

    <main>
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

main {
  flex: 1;
}
</style>
