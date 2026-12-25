<template>
  <div class="d-flex flex-column align-center justify-center py-12">
    <svg width="84" height="64" viewBox="0 0 84 64" fill="none">
      <rect x="8" y="10" width="34" height="46" rx="4" fill="#34265C" />
      <rect x="42" y="10" width="34" height="46" rx="4" fill="#F9C74F" stroke="#34265C" stroke-width="3" />
      <rect class="bv-book-page" x="42" y="12" width="30" height="42" rx="3" fill="#FFF8E7" stroke="#34265C" stroke-width="2" />
    </svg>
    <div class="font-display text-subtitle-1 mt-3 font-weight-bold" style="color: var(--bv-purple);">
      {{ label }}
    </div>
  </div>
</template>
<script setup>
defineProps({ label: { type: String, default: 'Turning pages for you...' } })
</script>
