<template>
  <div>
    <v-btn variant="text" class="mb-4 px-0 font-weight-bold" to="/catalogue">← Back to Catalogue</v-btn>
    <BookLoading v-if="loading" />
    <template v-else-if="book">
      <div class="bv-card pa-6 pa-md-8 mb-6">
        <v-row>
          <v-col cols="12" sm="4" md="3">
            <div class="rounded-xl pa-5 d-flex flex-column justify-space-between text-white" :style="{ background: book.coverColor, minHeight: '260px', borderLeft: `10px solid ${book.coverAccent}` }">
              <div class="text-caption text-uppercase font-weight-bold" style="opacity:0.85;">{{ book.department }}</div>
              <div class="font-display text-h5 font-weight-bold">{{ book.title }}</div>
              <div class="text-caption" style="opacity:0.85;">{{ book.publicationYear }}</div>
            </div>
          </v-col>
          <v-col cols="12" sm="8" md="9">
            <div class="d-flex flex-wrap ga-2 mb-3">
              <span v-for="c in book.categories" :key="c.id" class="bv-pill" :style="{ background: c.accentColor, color: '#252525' }">{{ c.name }}</span>
            </div>
            <h1 class="font-display text-h4 font-weight-bold mb-1">{{ book.title }}</h1>
            <div class="text-subtitle-1 mb-4" style="color: var(--bv-muted);">by <strong>{{ book.authors.map(a => a.name).join(', ') }}</strong></div>
            <p class="text-body-1 mb-5" style="line-height: 1.65;">{{ book.description }}</p>
            <v-row dense class="pa-4 rounded-xl mb-5" style="background: rgba(232,220,255,0.28);">
              <v-col cols="6" sm="3"><div class="text-caption">ISBN</div><div class="font-weight-bold">{{ book.isbn }}</div></v-col>
              <v-col cols="6" sm="3"><div class="text-caption">Publisher</div><div class="font-weight-bold">{{ book.publisher }}</div></v-col>
              <v-col cols="6" sm="3"><div class="text-caption">Shelf Code</div><div class="font-weight-bold">{{ book.shelfCode }}</div></v-col>
              <v-col cols="6" sm="3"><div class="text-caption">Availability</div><div class="font-weight-bold">{{ book.availableCopies }} of {{ book.totalCopies }}</div></v-col>
            </v-row>
            <v-btn v-if="book.availableCopies === 0" size="large" class="bv-btn-peach" :loading="reserving" @click="reserve">
              Reserve This Book ({{ book.waitingReservations }} waiting)
            </v-btn>
            <v-chip v-else color="success" variant="flat" size="large">Available on shelf {{ book.shelfCode }}!</v-chip>
          </v-col>
        </v-row>
      </div>

      <div class="bv-card pa-6 mb-6">
        <h2 class="font-display text-h6 font-weight-bold mb-3">Physical Copies</h2>
        <v-table class="bv-table">
          <thead><tr><th>Barcode</th><th>Condition</th><th>Acquired</th><th>Status</th></tr></thead>
          <tbody>
            <tr v-for="c in book.copies" :key="c.id">
              <td class="font-weight-bold text-no-wrap">{{ c.barcode }}</td>
              <td>{{ c.itemCondition }}</td>
              <td class="text-no-wrap">{{ c.acquiredOn }}</td>
              <td><v-chip size="small" :color="c.status === 'AVAILABLE' ? 'success' : 'warning'" variant="tonal">{{ c.status }}</v-chip></td>
            </tr>
          </tbody>
        </v-table>
      </div>

      <template v-if="related.length">
        <h2 class="font-display text-h5 font-weight-bold mb-4">You Might Also Like</h2>
        <v-row>
          <v-col v-for="rb in related" :key="rb.id" cols="12" sm="6" md="3">
            <BookCard :book="rb" @select="() => router.push(`/catalogue/${rb.id}`)" />
          </v-col>
        </v-row>
      </template>
    </template>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/api/client'
import { useUiStore } from '@/stores/ui'
import BookCard from '@/components/BookCard.vue'
import BookLoading from '@/components/BookLoading.vue'

const route = useRoute()
const router = useRouter()
const ui = useUiStore()
const loading = ref(true)
const reserving = ref(false)
const book = ref(null)
const related = ref([])

async function load(id) {
  loading.value = true
  try {
    const { data } = await api.get(`/books/${id}`)
    book.value = data
    const rel = await api.get('/books', { params: { department: data.department, size: 5 } })
    related.value = rel.data.content.filter((x) => x.id !== data.id).slice(0, 4)
  } catch (err) { ui.error(err) } finally { loading.value = false }
}

async function reserve() {
  reserving.value = true
  try {
    await api.post(`/books/${book.value.id}/reserve`)
    ui.success('Reserved! We will hold the next returned copy for you.')
    await load(book.value.id)
  } catch (err) { ui.error(err) } finally { reserving.value = false }
}

watch(() => route.params.id, (id) => id && load(id), { immediate: true })
</script>
