<template>
  <div class="bv-card bv-sticker pa-10 text-center">
    <div class="d-flex justify-center mb-3">
      <SmilingBooks :width="140" />
    </div>
    <h3 class="font-display text-h6 font-weight-bold mb-1">{{ title }}</h3>
    <p class="text-body-2 mb-4" style="color: var(--bv-muted); max-width: 380px; margin: 0 auto;">{{ message }}</p>
    <slot />
  </div>
</template>
<script setup>
import SmilingBooks from '@/components/illustrations/SmilingBooks.vue'
defineProps({
  title: { type: String, default: 'Nothing on this shelf yet!' },
  message: { type: String, default: 'Try another filter or explore a new category.' }
})
</script>
