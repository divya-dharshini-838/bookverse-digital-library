<template>
  <div class="bv-card bv-card-hover d-flex flex-column h-100 overflow-hidden cursor-pointer" @click="$emit('select', book)">
    <div class="book-cover" :style="{ background: book.coverColor || '#34265C' }">
      <div class="book-spine" :style="{ background: book.coverAccent || '#F9C74F' }"></div>
      <div class="book-cover-body">
        <div class="d-flex justify-space-between align-center ga-2">
          <span class="cover-dept text-truncate">{{ book.department }}</span>
          <span class="cover-year">{{ book.publicationYear }}</span>
        </div>
        <div class="cover-title font-display">{{ book.title }}</div>
        <div class="cover-author text-truncate">{{ authorText }}</div>
      </div>
    </div>

    <div class="pa-4 d-flex flex-column flex-grow-1">
      <div class="font-display font-weight-bold text-body-1 mb-1" style="line-height:1.25;">{{ book.title }}</div>
      <div class="text-caption mb-3" style="color: var(--bv-muted);">{{ authorText }}</div>
      <div class="mt-auto d-flex align-center justify-space-between ga-2">
        <span
          class="bv-pill"
          :style="book.availableCopies > 0 ? 'background:#CDEFD5;color:#1D5B34;' : 'background:#FFE0D6;color:#9B361C;'"
        >
          {{ book.availableCopies > 0 ? `${book.availableCopies} available` : 'Waitlist' }}
        </span>
        <span class="text-caption font-weight-bold" style="color: var(--bv-muted);">{{ book.shelfCode }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ book: { type: Object, required: true } })
defineEmits(['select'])
const authorText = computed(() => props.book.authors?.map((a) => a.name).join(', ') || 'Unknown Author')
</script>

<style scoped>
.book-cover {
  height: 176px;
  display: flex;
  position: relative;
  color: #fff8e7;
}
.book-spine {
  width: 10px;
  flex-shrink: 0;
  opacity: 0.92;
}
.book-cover-body {
  flex: 1;
  min-width: 0;
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.cover-dept {
  font-size: 0.68rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  opacity: 0.85;
  font-weight: 800;
}
.cover-year {
  font-size: 0.72rem;
  font-weight: 800;
  opacity: 0.9;
  flex-shrink: 0;
}
.cover-title {
  font-size: 1.05rem;
  line-height: 1.22;
  font-weight: 700;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.cover-author {
  font-size: 0.74rem;
  opacity: 0.82;
  border-top: 1px solid rgba(255, 248, 231, 0.25);
  padding-top: 6px;
}
</style>
