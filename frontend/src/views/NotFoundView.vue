<template>
  <div class="bv-paper-bg d-flex flex-column align-center justify-center text-center pa-8" style="min-height: 100vh;">
    <OwlMascot :size="120" class="mb-4" />
    <h1 class="font-display text-h2 font-weight-bold mb-2" style="color: #34265C;">404</h1>
    <p class="text-h6 mb-6" style="color: #5F5B6B;">Oops! That bookshelf must have wandered off.</p>
    <v-btn size="large" class="bv-btn-yellow" to="/">Take Me Home</v-btn>
  </div>
</template>
<script setup>
import OwlMascot from '@/components/illustrations/OwlMascot.vue'
</script>
