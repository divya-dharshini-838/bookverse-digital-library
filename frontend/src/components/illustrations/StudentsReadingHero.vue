<template>
  <svg viewBox="0 0 560 400" fill="none" xmlns="http://www.w3.org/2000/svg" style="width:100%;height:auto;" role="img" aria-label="Students reading together with floating books and stars">
    <!-- Soft organic backdrop blobs -->
    <ellipse cx="290" cy="215" rx="220" ry="155" fill="#E8DCFF" opacity="0.8" />
    <circle cx="430" cy="120" r="78" fill="#CDEBFF" opacity="0.7" />
    <circle cx="145" cy="285" r="70" fill="#CDEFD5" opacity="0.7" />
    <!-- Ground cushion -->
    <ellipse cx="285" cy="345" rx="220" ry="24" fill="#F9C74F" opacity="0.35" />

    <!-- Giant open book bench -->
    <path d="M115 280 Q200 260 285 285 Q370 260 455 280 L470 332 Q370 310 285 338 Q200 310 100 332 Z" fill="#34265C" />
    <path d="M125 274 Q205 256 285 280 L285 325 Q205 300 112 318 Z" fill="#FFF8E7" stroke="#34265C" stroke-width="2.5" />
    <path d="M445 274 Q365 256 285 280 L285 325 Q365 300 458 318 Z" fill="#FFF8E7" stroke="#34265C" stroke-width="2.5" />

    <!-- Student Left (Reading) -->
    <g>
      <circle cx="195" cy="170" r="30" fill="#FFCCB6" stroke="#34265C" stroke-width="3" />
      <!-- Hair -->
      <path d="M164 170 C162 135 224 130 227 168 C215 152 190 150 164 170 Z" fill="#34265C" />
      <circle cx="188" cy="173" r="3" fill="#252525" />
      <circle cx="206" cy="173" r="3" fill="#252525" />
      <path d="M192 184 Q197 189 202 184" stroke="#34265C" stroke-width="2.5" stroke-linecap="round" />
      <!-- Sweater -->
      <path d="M158 265 C158 215 232 215 232 265 Z" fill="#FF9874" stroke="#34265C" stroke-width="3" />
      <!-- Book held -->
      <rect x="174" y="218" width="52" height="36" rx="5" fill="#F9C74F" stroke="#34265C" stroke-width="3" />
      <line x1="200" y1="218" x2="200" y2="254" stroke="#34265C" stroke-width="2.5" />
    </g>

    <!-- Student Right (Happy reader with glasses) -->
    <g>
      <circle cx="355" cy="164" r="31" fill="#E8B490" stroke="#34265C" stroke-width="3" />
      <path d="M324 166 C322 126 388 122 390 168 C378 148 345 148 324 166 Z" fill="#252525" />
      <circle cx="344" cy="168" r="8" fill="#FFF8E7" stroke="#34265C" stroke-width="2.5" />
      <circle cx="368" cy="168" r="8" fill="#FFF8E7" stroke="#34265C" stroke-width="2.5" />
      <circle cx="344" cy="168" r="2.8" fill="#252525" />
      <circle cx="368" cy="168" r="2.8" fill="#252525" />
      <path d="M350 183 Q356 189 363 183" stroke="#34265C" stroke-width="2.5" stroke-linecap="round" />
      <!-- Hoodie -->
      <path d="M316 268 C316 210 398 210 398 268 Z" fill="#4E3B82" stroke="#34265C" stroke-width="3" />
      <!-- Open pastel book -->
      <path d="M326 226 L360 218 L394 226 L390 256 L360 249 L330 256 Z" fill="#CDEFD5" stroke="#34265C" stroke-width="3" />
      <line x1="360" y1="218" x2="360" y2="249" stroke="#34265C" stroke-width="2.5" />
    </g>

    <!-- Cute Owl peeking in middle -->
    <g class="bv-float-slow">
      <ellipse cx="275" cy="222" rx="22" ry="25" fill="#34265C" />
      <ellipse cx="275" cy="229" rx="14" ry="15" fill="#FFF8E7" />
      <circle cx="267" cy="212" r="7" fill="#FFF8E7" stroke="#F9C74F" stroke-width="2.5" />
      <circle cx="283" cy="212" r="7" fill="#FFF8E7" stroke="#F9C74F" stroke-width="2.5" />
      <circle cx="267" cy="212" r="2.5" fill="#252525" />
      <circle cx="283" cy="212" r="2.5" fill="#252525" />
      <polygon points="271,218 279,218 275,224" fill="#F9C74F" />
    </g>

    <!-- Floating Books -->
    <g class="bv-float">
      <rect x="64" y="88" width="66" height="44" rx="8" transform="rotate(-14 64 88)" fill="#F9C74F" stroke="#34265C" stroke-width="3" />
      <line x1="75" y1="106" x2="112" y2="97" stroke="#34265C" stroke-width="2.5" stroke-linecap="round" />
      <line x1="78" y1="116" x2="106" y2="109" stroke="#34265C" stroke-width="2.5" stroke-linecap="round" />
    </g>

    <g class="bv-float-slow">
      <rect x="424" y="66" width="64" height="42" rx="8" transform="rotate(13 424 66)" fill="#FF9874" stroke="#34265C" stroke-width="3" />
      <circle cx="450" cy="94" r="7" fill="#FFF8E7" />
    </g>

    <!-- Floating Pencil -->
    <g class="bv-float" transform="rotate(-32 455 215)">
      <rect x="430" y="205" width="68" height="14" rx="3" fill="#F9C74F" stroke="#34265C" stroke-width="2.5" />
      <polygon points="498,205 516,212 498,219" fill="#FFF8E7" stroke="#34265C" stroke-width="2.5" />
      <polygon points="510,209.5 516,212 510,214.5" fill="#34265C" />
      <rect x="418" y="205" width="12" height="14" rx="3" fill="#FF9874" stroke="#34265C" stroke-width="2.5" />
    </g>

    <!-- Decorative Stars -->
    <path d="M275 56 L279 42 L283 56 L297 60 L283 64 L279 78 L275 64 L261 60 Z" fill="#F9C74F" stroke="#34265C" stroke-width="2" />
    <path d="M108 195 L111 186 L114 195 L123 198 L114 201 L111 210 L108 201 L99 198 Z" fill="#FF9874" />
    <path d="M405 145 L408 138 L411 145 L418 148 L411 151 L408 158 L405 151 L398 148 Z" fill="#34265C" />
    <circle cx="165" cy="86" r="6" fill="#CDEFD5" stroke="#34265C" stroke-width="2" />
    <circle cx="378" cy="70" r="7" fill="#E8DCFF" stroke="#34265C" stroke-width="2" />
  </svg>
</template>
