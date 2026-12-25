<template>
  <div>
    <div class="d-flex flex-wrap align-center justify-space-between ga-4 mb-5">
      <div>
        <h1 class="font-display text-h4 font-weight-bold" style="color: var(--bv-purple);">Explore Books</h1>
        <p class="text-body-2 mb-0" style="color: var(--bv-muted);">Search by title, author, ISBN, or browse by reading world.</p>
      </div>
      <v-btn-toggle v-model="viewMode" mandatory density="compact" rounded="xl" color="primary">
        <v-btn value="grid"><LayoutGrid :size="16" class="mr-1" /> Grid</v-btn>
        <v-btn value="list"><List :size="16" class="mr-1" /> List</v-btn>
      </v-btn-toggle>
    </div>

    <div class="bv-card pa-4 mb-6">
      <v-row dense align="center">
        <v-col cols="12" md="5">
          <v-text-field v-model="q" label="Search title, author, ISBN..." hide-details clearable @keyup.enter="load(1)" />
        </v-col>
        <v-col cols="12" sm="6" md="3">
          <v-select v-model="department" label="Department" :items="['All', ...departments]" hide-details />
        </v-col>
        <v-col cols="6" md="2">
          <v-switch v-model="availableOnly" label="Available" color="success" hide-details density="compact" />
        </v-col>
        <v-col cols="6" md="2" class="text-right">
          <v-btn class="bv-btn-primary" block @click="load(1)">Search</v-btn>
        </v-col>
      </v-row>
      <div class="d-flex flex-wrap ga-2 mt-4">
        <v-chip :color="categoryId === null ? 'primary' : 'default'" :variant="categoryId === null ? 'flat' : 'outlined'" @click="pickCat(null)">All Worlds</v-chip>
        <v-chip v-for="c in categories" :key="c.id" :color="categoryId === c.id ? 'primary' : 'default'" :variant="categoryId === c.id ? 'flat' : 'outlined'" @click="pickCat(c.id)">{{ c.name }}</v-chip>
      </div>
    </div>

    <BookLoading v-if="loading" />
    <EmptyState v-else-if="!books.length" title="No books match that search!" message="Try clearing a filter or searching another author." />

    <v-row v-else-if="viewMode === 'grid'">
      <v-col v-for="b in books" :key="b.id" cols="12" sm="6" md="4" lg="3">
        <BookCard :book="b" @select="() => router.push(`/catalogue/${b.id}`)" />
      </v-col>
    </v-row>

    <div v-else class="bv-card overflow-hidden">
      <v-table class="bv-table">
        <thead><tr><th>Title</th><th>Authors</th><th>Department</th><th>Shelf</th><th>Availability</th></tr></thead>
        <tbody>
          <tr v-for="b in books" :key="b.id" class="cursor-pointer" @click="router.push(`/catalogue/${b.id}`)">
            <td class="font-weight-bold">{{ b.title }}</td>
            <td>{{ b.authors.map(a => a.name).join(', ') }}</td>
            <td>{{ b.department }}</td>
            <td class="text-no-wrap">{{ b.shelfCode }}</td>
            <td class="text-no-wrap"><v-chip size="small" :color="b.availableCopies > 0 ? 'success' : 'warning'" variant="tonal">{{ b.availableCopies }} / {{ b.totalCopies }}</v-chip></td>
          </tr>
        </tbody>
      </v-table>
    </div>

    <div class="d-flex justify-center mt-6" v-if="totalPages > 1">
      <v-pagination v-model="page" :length="totalPages" color="primary" @update:model-value="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { LayoutGrid, List } from 'lucide-vue-next'
import api from '@/api/client'
import { useUiStore } from '@/stores/ui'
import BookCard from '@/components/BookCard.vue'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const ui = useUiStore()
const loading = ref(false)
const viewMode = ref('grid')
const q = ref(route.query.q || '')
const categoryId = ref(null)
const department = ref('All')
const availableOnly = ref(false)
const books = ref([])
const categories = ref([])
const departments = ref([])
const page = ref(1)
const totalPages = ref(1)

async function load(p = 1) {
  page.value = p
  loading.value = true
  try {
    const { data } = await api.get('/books', {
      params: { q: q.value || undefined, categoryId: categoryId.value || undefined, department: department.value !== 'All' ? department.value : undefined, availableOnly: availableOnly.value, page: p - 1, size: 12 }
    })
    books.value = data.content
    totalPages.value = Math.max(1, data.totalPages)
  } catch (err) { ui.error(err) } finally { loading.value = false }
}

function pickCat(id) { categoryId.value = id; load(1) }
watch([department, availableOnly], () => load(1))

onMounted(async () => {
  try {
    const [cRes, dRes] = await Promise.all([api.get('/categories'), api.get('/departments')])
    categories.value = cRes.data
    departments.value = dRes.data
  } catch (err) { ui.error(err) }
  load(1)
})
</script>
