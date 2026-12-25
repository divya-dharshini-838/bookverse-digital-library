<template>
  <svg :width="width" viewBox="0 0 260 200" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Person reading peacefully under a tree">
    <ellipse cx="130" cy="180" rx="108" ry="14" fill="#CDEFD5" />
    <!-- Tree trunk -->
    <path d="M88 180 L94 98 L118 98 L124 180 Z" fill="#7B5238" stroke="#34265C" stroke-width="3" />
    <!-- Tree foliage -->
    <circle cx="106" cy="70" r="52" fill="#CDEFD5" stroke="#34265C" stroke-width="3" />
    <circle cx="68" cy="84" r="32" fill="#9FDDB0" stroke="#34265C" stroke-width="2.5" />
    <circle cx="148" cy="82" r="30" fill="#9FDDB0" stroke="#34265C" stroke-width="2.5" />
    <!-- Tiny fruits / sparkles -->
    <circle cx="88" cy="56" r="5" fill="#FF9874" />
    <circle cx="128" cy="64" r="5" fill="#F9C74F" />
    <!-- Reader sitting by trunk -->
    <circle cx="152" cy="126" r="18" fill="#E8B490" stroke="#34265C" stroke-width="2.5" />
    <path d="M134 124 C134 104 170 104 170 124 Z" fill="#34265C" />
    <path d="M126 178 C126 144 176 144 176 178 Z" fill="#FF9874" stroke="#34265C" stroke-width="2.5" />
    <rect x="148" y="148" width="38" height="24" rx="4" fill="#F9C74F" stroke="#34265C" stroke-width="2.5" />
    <line x1="167" y1="148" x2="167" y2="172" stroke="#34265C" stroke-width="2" />
    <!-- Sun -->
    <circle cx="214" cy="40" r="18" fill="#F9C74F" stroke="#34265C" stroke-width="2.5" />
  </svg>
</template>
<script setup>
defineProps({ width: { type: [Number, String], default: 240 } })
</script>
