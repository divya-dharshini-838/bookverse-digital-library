<template>
  <svg :width="width" viewBox="0 0 180 150" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Book stack with twinkling stars">
    <ellipse cx="90" cy="136" rx="64" ry="9" fill="#F9C74F" opacity="0.4" />
    <rect x="28" y="102" width="124" height="28" rx="7" fill="#34265C" />
    <rect x="38" y="72" width="106" height="28" rx="7" fill="#CDEBFF" stroke="#34265C" stroke-width="3" />
    <rect x="48" y="42" width="88" height="28" rx="7" fill="#FF9874" stroke="#34265C" stroke-width="3" />
    <path d="M90 12 L94 24 L106 28 L94 32 L90 44 L86 32 L74 28 L86 24 Z" fill="#F9C74F" stroke="#34265C" stroke-width="2" />
    <path d="M142 36 L144 43 L151 45 L144 47 L142 54 L140 47 L133 45 L140 43 Z" fill="#34265C" />
    <path d="M36 46 L38 51 L43 53 L38 55 L36 60 L34 55 L29 53 L34 51 Z" fill="#FF9874" />
  </svg>
</template>
<script setup>
defineProps({ width: { type: [Number, String], default: 160 } })
</script>
