<template>
  <svg :width="size" :height="size" viewBox="0 0 120 120" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="BookVerse Owl Mascot">
    <!-- Glow circle -->
    <circle cx="60" cy="62" r="50" fill="#E8DCFF" />
    <!-- Little tufts -->
    <path d="M35 30 L42 42 L28 42 Z" fill="#34265C" />
    <path d="M85 30 L92 42 L78 42 Z" fill="#34265C" />
    <!-- Body -->
    <ellipse cx="60" cy="69" rx="34" ry="37" fill="#34265C" />
    <!-- Belly -->
    <ellipse cx="60" cy="80" rx="22" ry="23" fill="#FFF8E7" />
    <path d="M49 76 Q53 81 57 76 M63 76 Q67 81 71 76 M55 86 Q60 91 65 86" stroke="#D9CBB0" stroke-width="2.5" stroke-linecap="round" />
    <!-- Wings -->
    <path d="M26 68 C19 80 24 94 36 96 C32 85 31 76 34 65 Z" fill="#4E3B82" />
    <path d="M94 68 C101 80 96 94 84 96 C88 85 89 76 86 65 Z" fill="#4E3B82" />
    <!-- Scarf -->
    <path d="M36 62 Q60 72 84 62 L81 69 Q60 78 39 69 Z" fill="#FF9874" />
    <path d="M68 68 L74 88 L64 85 Z" fill="#FF9874" />
    <!-- Eyes & glasses -->
    <circle cx="46" cy="50" r="13" fill="#FFF8E7" stroke="#F9C74F" stroke-width="3.5" />
    <circle cx="74" cy="50" r="13" fill="#FFF8E7" stroke="#F9C74F" stroke-width="3.5" />
    <line x1="59" y1="50" x2="61" y2="50" stroke="#F9C74F" stroke-width="3.5" />
    <circle cx="47" cy="50" r="5.5" fill="#252525" />
    <circle cx="73" cy="50" r="5.5" fill="#252525" />
    <circle cx="49" cy="48" r="2" fill="#FFFFFF" />
    <circle cx="75" cy="48" r="2" fill="#FFFFFF" />
    <!-- Beak -->
    <path d="M55 57 L65 57 L60 65 Z" fill="#F9C74F" />
    <!-- Tiny graduation cap -->
    <polygon points="60,12 90,23 60,33 30,23" fill="#252525" />
    <rect x="44" y="25" width="32" height="7" rx="3" fill="#34265C" />
    <path d="M88 23 L88 38" stroke="#F9C74F" stroke-width="2.5" stroke-linecap="round" />
    <circle cx="88" cy="40" r="3.5" fill="#F9C74F" />
    <!-- Feet -->
    <path d="M46 105 L44 111 M50 105 L50 112 M54 105 L56 111" stroke="#F9C74F" stroke-width="3" stroke-linecap="round" />
    <path d="M66 105 L64 111 M70 105 L70 112 M74 105 L76 111" stroke="#F9C74F" stroke-width="3" stroke-linecap="round" />
    <!-- Sparkle -->
    <path d="M18 32 L20 25 L22 32 L29 34 L22 36 L20 43 L18 36 L11 34 Z" fill="#F9C74F" />
  </svg>
</template>
<script setup>
defineProps({ size: { type: [Number, String], default: 72 } })
</script>
