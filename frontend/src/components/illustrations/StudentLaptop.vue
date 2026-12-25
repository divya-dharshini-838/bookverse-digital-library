<template>
  <svg :width="width" viewBox="0 0 220 170" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Student studying with laptop">
    <ellipse cx="110" cy="152" rx="84" ry="12" fill="#CDEBFF" />
    <circle cx="110" cy="54" r="26" fill="#E8B490" stroke="#34265C" stroke-width="3" />
    <path d="M84 52 C84 22 136 22 136 56 C126 42 96 42 84 52 Z" fill="#34265C" />
    <circle cx="102" cy="56" r="2.6" fill="#252525" />
    <circle cx="118" cy="56" r="2.6" fill="#252525" />
    <path d="M105 65 Q110 69 115 65" stroke="#34265C" stroke-width="2.2" stroke-linecap="round" />
    <path d="M68 148 C68 92 152 92 152 148 Z" fill="#F9C74F" stroke="#34265C" stroke-width="3" />
    <!-- Laptop -->
    <rect x="64" y="102" width="92" height="50" rx="8" fill="#34265C" />
    <circle cx="110" cy="127" r="9" fill="#FF9874" />
    <rect x="52" y="148" width="116" height="8" rx="4" fill="#4E3B82" />
    <!-- Stars -->
    <path d="M174 34 L177 24 L180 34 L190 37 L180 40 L177 50 L174 40 L164 37 Z" fill="#F9C74F" stroke="#34265C" stroke-width="1.8" />
    <circle cx="44" cy="48" r="6" fill="#FF9874" />
  </svg>
</template>
<script setup>
defineProps({ width: { type: [Number, String], default: 190 } })
</script>
