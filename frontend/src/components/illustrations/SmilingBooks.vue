<template>
  <svg :width="width" viewBox="0 0 180 140" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Smiling books stack">
    <ellipse cx="90" cy="126" rx="68" ry="10" fill="#E8DCFF" />
    <!-- Bottom book -->
    <rect x="24" y="88" width="132" height="32" rx="9" fill="#34265C" />
    <rect x="34" y="95" width="108" height="18" rx="4" fill="#FFF8E7" opacity="0.2" />
    <circle cx="72" cy="103" r="3" fill="#FFF8E7" />
    <circle cx="108" cy="103" r="3" fill="#FFF8E7" />
    <path d="M84 108 Q90 114 96 108" stroke="#F9C74F" stroke-width="2.5" stroke-linecap="round" />
    <!-- Middle book -->
    <rect x="32" y="54" width="116" height="32" rx="9" fill="#FF9874" stroke="#34265C" stroke-width="3" />
    <circle cx="74" cy="68" r="3" fill="#34265C" />
    <circle cx="106" cy="68" r="3" fill="#34265C" />
    <path d="M85 73 Q90 78 95 73" stroke="#34265C" stroke-width="2.5" stroke-linecap="round" />
    <!-- Top book -->
    <rect x="44" y="20" width="94" height="32" rx="9" fill="#F9C74F" stroke="#34265C" stroke-width="3" />
    <circle cx="78" cy="34" r="3" fill="#34265C" />
    <circle cx="104" cy="34" r="3" fill="#34265C" />
    <path d="M86 39 Q91 44 96 39" stroke="#34265C" stroke-width="2.5" stroke-linecap="round" />
    <!-- Stars -->
    <path d="M150 26 L152 19 L154 26 L161 28 L154 30 L152 37 L150 30 L143 28 Z" fill="#F9C74F" stroke="#34265C" stroke-width="1.5" />
    <circle cx="28" cy="36" r="5" fill="#CDEFD5" stroke="#34265C" stroke-width="2" />
  </svg>
</template>
<script setup>
defineProps({ width: { type: [Number, String], default: 160 } })
</script>
