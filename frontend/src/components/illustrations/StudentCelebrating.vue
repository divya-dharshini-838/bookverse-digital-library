<template>
  <svg :width="width" viewBox="0 0 220 180" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Student celebrating borrowing a book">
    <ellipse cx="110" cy="162" rx="74" ry="11" fill="#CDEFD5" />
    <!-- Confetti -->
    <rect x="42" y="34" width="10" height="10" rx="2" transform="rotate(20 42 34)" fill="#FF9874" />
    <rect x="168" y="28" width="10" height="10" rx="2" transform="rotate(-15 168 28)" fill="#F9C74F" />
    <circle cx="56" cy="72" r="5" fill="#34265C" />
    <circle cx="176" cy="74" r="6" fill="#CDEBFF" stroke="#34265C" stroke-width="2" />
    <!-- Raised arms -->
    <path d="M84 114 L52 72" stroke="#34265C" stroke-width="9" stroke-linecap="round" />
    <path d="M136 114 L168 72" stroke="#34265C" stroke-width="9" stroke-linecap="round" />
    <!-- Book in air -->
    <rect x="150" y="42" width="38" height="28" rx="6" transform="rotate(14 150 42)" fill="#F9C74F" stroke="#34265C" stroke-width="2.5" />
    <!-- Body -->
    <path d="M74 160 C74 102 146 102 146 160 Z" fill="#34265C" />
    <!-- Head -->
    <circle cx="110" cy="64" r="26" fill="#FFCCB6" stroke="#34265C" stroke-width="3" />
    <path d="M84 62 C82 30 138 30 136 62 C124 46 96 46 84 62 Z" fill="#252525" />
    <path d="M100 64 Q103 60 106 64 M114 64 Q117 60 120 64" stroke="#252525" stroke-width="2.4" stroke-linecap="round" />
    <path d="M102 74 Q110 82 118 74" stroke="#34265C" stroke-width="2.8" stroke-linecap="round" />
  </svg>
</template>
<script setup>
defineProps({ width: { type: [Number, String], default: 180 } })
</script>
