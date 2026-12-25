<template>
  <svg :width="width" viewBox="0 0 240 190" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Librarian arranging books">
    <rect x="20" y="20" width="120" height="150" rx="12" fill="#FFF8E7" stroke="#34265C" stroke-width="3.5" />
    <line x1="20" y1="68" x2="140" y2="68" stroke="#34265C" stroke-width="3.5" />
    <line x1="20" y1="118" x2="140" y2="118" stroke="#34265C" stroke-width="3.5" />
    <!-- Shelf books -->
    <rect x="34" y="34" width="16" height="32" rx="3" fill="#FF9874" stroke="#34265C" stroke-width="2" />
    <rect x="54" y="28" width="18" height="38" rx="3" fill="#34265C" />
    <rect x="76" y="36" width="16" height="30" rx="3" fill="#F9C74F" stroke="#34265C" stroke-width="2" />
    <rect x="34" y="82" width="18" height="34" rx="3" fill="#CDEBFF" stroke="#34265C" stroke-width="2" />
    <rect x="56" y="80" width="16" height="36" rx="3" fill="#CDEFD5" stroke="#34265C" stroke-width="2" />
    <rect x="96" y="84" width="16" height="32" rx="3" fill="#E8DCFF" stroke="#34265C" stroke-width="2" />
    <rect x="34" y="130" width="20" height="36" rx="3" fill="#F9C74F" stroke="#34265C" stroke-width="2" />
    <rect x="58" y="134" width="16" height="32" rx="3" fill="#34265C" />
    <!-- Librarian -->
    <circle cx="178" cy="64" r="24" fill="#FFCCB6" stroke="#34265C" stroke-width="3" />
    <path d="M154 62 C154 34 202 34 202 64 C192 50 166 50 154 62 Z" fill="#34265C" />
    <circle cx="170" cy="67" r="2.5" fill="#252525" />
    <circle cx="186" cy="67" r="2.5" fill="#252525" />
    <path d="M174 75 Q178 79 182 75" stroke="#34265C" stroke-width="2.2" stroke-linecap="round" />
    <path d="M148 168 C148 106 208 106 208 168 Z" fill="#CDEFD5" stroke="#34265C" stroke-width="3" />
    <!-- Book being placed -->
    <rect x="116" y="92" width="32" height="22" rx="4" transform="rotate(-12 116 92)" fill="#FF9874" stroke="#34265C" stroke-width="2.5" />
  </svg>
</template>
<script setup>
defineProps({ width: { type: [Number, String], default: 200 } })
</script>
