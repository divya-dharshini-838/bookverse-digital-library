<template>
  <div>
    <div class="d-flex flex-wrap justify-space-between align-center ga-3 mb-5">
      <div>
        <h1 class="font-display text-h4 font-weight-bold">Manage Books</h1>
        <p class="text-body-2 mb-0" style="color: var(--bv-muted);">Add new titles, edit metadata, manage cover styles, and update shelf copies.</p>
      </div>
      <v-btn class="bv-btn-primary" @click="openBook()">+ Add Book</v-btn>
    </div>

    <div class="bv-card pa-4 mb-5">
      <v-row dense align="center">
        <v-col cols="12" sm="8" md="6">
          <v-text-field
            v-model="search"
            label="Search title, author, ISBN, shelf..."
            hide-details
            clearable
            density="compact"
            @keyup.enter="load"
          />
        </v-col>
        <v-col cols="12" sm="4" md="3">
          <v-btn class="bv-btn-yellow" block @click="load">Filter Catalogue</v-btn>
        </v-col>
        <v-col cols="12" md="3" class="text-md-right text-caption font-weight-bold" style="color: var(--bv-muted);">
          Showing {{ books.length }} title(s)
        </v-col>
      </v-row>
    </div>

    <BookLoading v-if="loading" />
    <EmptyState v-else-if="!books.length" title="No books found" message="Try clearing the search or click '+ Add Book' to create a new title." />

    <div v-else class="bv-card overflow-hidden">
      <div class="overflow-x-auto">
        <v-table class="bv-table">
          <thead>
            <tr>
              <th>Title</th>
              <th>Department</th>
              <th>ISBN</th>
              <th>Shelf</th>
              <th>Featured</th>
              <th>Copies</th>
              <th class="text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="b in books" :key="b.id">
              <td>
                <div class="d-flex align-center ga-3">
                  <span class="d-inline-block flex-shrink-0" :style="{ width: '18px', minWidth: '18px', height: '26px', borderRadius: '5px', background: b.coverColor || '#34265C', borderLeft: `4px solid ${b.coverAccent || '#F9C74F'}` }"></span>
                  <div class="font-weight-bold">{{ b.title }}</div>
                </div>
              </td>
              <td>{{ b.department }}</td>
              <td class="text-no-wrap">{{ b.isbn }}</td>
              <td class="text-no-wrap">{{ b.shelfCode }}</td>
              <td>
                <v-chip v-if="b.featured" size="x-small" color="warning" variant="flat">Featured</v-chip>
                <span v-else class="text-caption" style="color: var(--bv-muted);">—</span>
              </td>
              <td class="text-no-wrap">
                <v-chip size="small" :color="b.availableCopies > 0 ? 'success' : 'warning'" variant="tonal">
                  {{ b.availableCopies }} / {{ b.totalCopies }}
                </v-chip>
              </td>
              <td class="text-right text-no-wrap">
                <v-btn size="x-small" variant="text" @click="openCopies(b)">Copies</v-btn>
                <v-btn size="x-small" variant="text" @click="openBook(b)">Edit</v-btn>
                <v-btn size="x-small" color="error" variant="text" @click="confirmDelete(b)">Delete</v-btn>
              </td>
            </tr>
          </tbody>
        </v-table>
      </div>
    </div>

    <!-- Add / Edit Book Dialog -->
    <v-dialog v-model="bookDialog" max-width="640">
      <div class="bv-card pa-6">
        <h3 class="font-display text-h6 font-weight-bold mb-4">{{ editingId ? 'Edit Book' : 'New Book' }}</h3>
        <v-form @submit.prevent="saveBook">
          <v-row dense>
            <v-col cols="12" sm="6"><v-text-field v-model="form.isbn" label="ISBN" required /></v-col>
            <v-col cols="12" sm="6"><v-text-field v-model="form.shelfCode" label="Shelf Code" required /></v-col>
            <v-col cols="12"><v-text-field v-model="form.title" label="Title" required /></v-col>
            <v-col cols="12"><v-text-field v-model="form.subtitle" label="Subtitle (optional)" /></v-col>
            <v-col cols="12" sm="6"><v-text-field v-model="form.publisher" label="Publisher" required /></v-col>
            <v-col cols="6" sm="3"><v-text-field v-model.number="form.publicationYear" label="Year" type="number" /></v-col>
            <v-col cols="6" sm="3"><v-text-field v-model="form.department" label="Department" required /></v-col>
            <v-col cols="12" sm="6"><v-autocomplete v-model="form.authorIds" :items="authors" item-title="name" item-value="id" label="Authors" multiple chips /></v-col>
            <v-col cols="12" sm="6"><v-autocomplete v-model="form.categoryIds" :items="categories" item-title="name" item-value="id" label="Categories" multiple chips /></v-col>
            <v-col cols="6" sm="4"><v-text-field v-model="form.coverColor" label="Cover Color (Hex)" /></v-col>
            <v-col cols="6" sm="4"><v-text-field v-model="form.coverAccent" label="Spine Accent (Hex)" /></v-col>
            <v-col cols="12" sm="4" class="d-flex align-center">
              <v-switch v-model="form.featured" label="Featured" color="warning" hide-details density="compact" />
            </v-col>
            <v-col cols="12"><v-textarea v-model="form.description" label="Description" rows="2" /></v-col>
          </v-row>
          <div class="d-flex justify-end ga-2 mt-2">
            <v-btn variant="text" @click="bookDialog = false">Cancel</v-btn>
            <v-btn type="submit" class="bv-btn-primary" :loading="saving">Save Book</v-btn>
          </div>
        </v-form>
      </div>
    </v-dialog>

    <!-- Copies Dialog -->
    <v-dialog v-model="copyDialog" max-width="640">
      <div class="bv-card pa-6">
        <h3 class="font-display text-h6 font-weight-bold mb-3">Copies — {{ activeDetail?.title }}</h3>
        <div class="d-flex flex-wrap ga-2 mb-4">
          <v-text-field v-model="newBarcode" label="New Barcode (e.g. BV-2001)" hide-details density="compact" style="min-width: 220px;" />
          <v-select v-model="newCondition" :items="conditions" label="Condition" hide-details density="compact" style="max-width: 150px;" />
          <v-btn class="bv-btn-yellow" height="40" @click="addCopy">Add Copy</v-btn>
        </div>
        <v-table class="bv-table" density="compact" v-if="activeDetail?.copies?.length">
          <thead><tr><th>Barcode</th><th>Condition</th><th>Status</th></tr></thead>
          <tbody>
            <tr v-for="c in activeDetail.copies" :key="c.id">
              <td class="font-weight-bold text-no-wrap">{{ c.barcode }}</td>
              <td>
                <v-select
                  :model-value="c.itemCondition"
                  :items="conditions"
                  density="compact"
                  hide-details
                  variant="plain"
                  style="max-width: 130px;"
                  @update:model-value="(val) => updateCopy(c.barcode, val, c.status)"
                />
              </td>
              <td>
                <v-select
                  :model-value="c.status"
                  :items="copyStatuses"
                  density="compact"
                  hide-details
                  variant="plain"
                  style="max-width: 150px;"
                  @update:model-value="(val) => updateCopy(c.barcode, c.itemCondition, val)"
                />
              </td>
            </tr>
          </tbody>
        </v-table>
        <EmptyState v-else title="No copies yet" message="Add a physical barcode copy above." />
        <div class="d-flex justify-end mt-4">
          <v-btn variant="text" @click="copyDialog = false">Close</v-btn>
        </div>
      </div>
    </v-dialog>

    <!-- Delete Confirmation Dialog -->
    <v-dialog v-model="deleteDialog" max-width="400">
      <div class="bv-card pa-6">
        <h3 class="font-display text-h6 font-weight-bold mb-2">Delete Book?</h3>
        <p class="text-body-2 mb-4" style="color: var(--bv-muted);">
          Are you sure you want to delete <strong>{{ bookToDelete?.title }}</strong>? This cannot be undone.
        </p>
        <div class="d-flex justify-end ga-2">
          <v-btn variant="text" @click="deleteDialog = false">Cancel</v-btn>
          <v-btn color="error" variant="flat" rounded="lg" @click="removeConfirmed">Delete</v-btn>
        </div>
      </div>
    </v-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import api from '@/api/client'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

const ui = useUiStore()
const loading = ref(true)
const saving = ref(false)
const search = ref('')
const books = ref([])
const authors = ref([])
const categories = ref([])
const bookDialog = ref(false)
const copyDialog = ref(false)
const deleteDialog = ref(false)
const bookToDelete = ref(null)
const editingId = ref(null)
const activeDetail = ref(null)
const newBarcode = ref('')
const newCondition = ref('NEW')

const conditions = ['NEW', 'GOOD', 'FAIR', 'DAMAGED']
const copyStatuses = ['AVAILABLE', 'ON_LOAN', 'RESERVED', 'DAMAGED', 'LOST']

const form = reactive({
  isbn: '', title: '', subtitle: '', publisher: '', publicationYear: 2026,
  department: 'Computer Science', language: 'English', shelfCode: 'CS-A1-01',
  coverColor: '#34265C', coverAccent: '#F9C74F', description: '',
  featured: false, authorIds: [], categoryIds: []
})

async function load() {
  loading.value = true
  try {
    const [b, a, c] = await Promise.all([
      api.get('/books', { params: { q: search.value || undefined, size: 100 } }),
      api.get('/authors'),
      api.get('/categories')
    ])
    books.value = b.data.content
    authors.value = a.data
    categories.value = c.data
  } catch (e) { ui.error(e) } finally { loading.value = false }
}

function openBook(b = null) {
  editingId.value = b?.id || null
  if (b) {
    Object.assign(form, {
      ...b,
      authorIds: (b.authors || []).map((x) => x.id),
      categoryIds: (b.categories || []).map((x) => x.id)
    })
  } else {
    Object.assign(form, {
      isbn: '', title: '', subtitle: '', publisher: '', publicationYear: 2026,
      department: 'Computer Science', language: 'English', shelfCode: 'CS-A1-01',
      coverColor: '#34265C', coverAccent: '#F9C74F', description: '',
      featured: false, authorIds: [], categoryIds: []
    })
  }
  bookDialog.value = true
}

async function saveBook() {
  if (!form.title.trim() || !form.isbn.trim()) {
    ui.info('Title and ISBN are required.')
    return
  }
  saving.value = true
  try {
    if (editingId.value) await api.put(`/books/${editingId.value}`, form)
    else await api.post('/books', form)
    ui.success(editingId.value ? 'Book updated!' : 'Book added to catalogue!')
    bookDialog.value = false
    await load()
  } catch (e) { ui.error(e) } finally { saving.value = false }
}

function confirmDelete(b) {
  bookToDelete.value = b
  deleteDialog.value = true
}

async function removeConfirmed() {
  if (!bookToDelete.value) return
  try {
    await api.delete(`/books/${bookToDelete.value.id}`)
    ui.success('Book deleted')
    deleteDialog.value = false
    bookToDelete.value = null
    await load()
  } catch (e) { ui.error(e) }
}

async function openCopies(b) {
  try {
    const { data } = await api.get(`/books/${b.id}`)
    activeDetail.value = data
    copyDialog.value = true
  } catch (e) { ui.error(e) }
}

async function addCopy() {
  if (!newBarcode.value.trim()) {
    ui.info('Please enter a barcode.')
    return
  }
  try {
    await api.post(`/books/${activeDetail.value.id}/copies`, {
      barcode: newBarcode.value.trim(),
      itemCondition: newCondition.value
    })
    newBarcode.value = ''
    const { data } = await api.get(`/books/${activeDetail.value.id}`)
    activeDetail.value = data
    await load()
    ui.success('Copy added!')
  } catch (e) { ui.error(e) }
}

async function updateCopy(barcode, itemCondition, status) {
  try {
    await api.patch(`/copies/${encodeURIComponent(barcode)}`, { itemCondition, status })
    const { data } = await api.get(`/books/${activeDetail.value.id}`)
    activeDetail.value = data
    await load()
    ui.success(`Updated copy ${barcode}`)
  } catch (e) { ui.error(e) }
}

onMounted(load)
</script>
