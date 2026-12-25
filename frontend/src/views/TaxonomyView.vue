<template>
  <div>
    <h1 class="font-display text-h4 font-weight-bold mb-1">Authors &amp; Categories</h1>
    <p class="text-body-2 mb-5" style="color: var(--bv-muted);">Organize your reading worlds and author directory.</p>

    <BookLoading v-if="loading" />

    <v-row v-else>
      <v-col cols="12" md="6">
        <div class="bv-card pa-5 h-100">
          <div class="d-flex justify-space-between align-center mb-3">
            <h2 class="font-display text-h6 font-weight-bold">Authors ({{ authors.length }})</h2>
            <v-btn size="small" class="bv-btn-primary" @click="openAuthor()">+ Add</v-btn>
          </div>
          <EmptyState v-if="!authors.length" title="No authors yet" message="Add an author to link to books." />
          <v-table v-else class="bv-table" density="compact">
            <thead><tr><th>Name</th><th class="text-right">Action</th></tr></thead>
            <tbody>
              <tr v-for="a in authors" :key="a.id">
                <td>
                  <div class="font-weight-bold">{{ a.name }}</div>
                  <div v-if="a.bio" class="text-caption text-truncate" style="color: var(--bv-muted); max-width: 240px;">{{ a.bio }}</div>
                </td>
                <td class="text-right text-no-wrap">
                  <v-btn size="x-small" variant="text" @click="openAuthor(a)">Edit</v-btn>
                  <v-btn size="x-small" color="error" variant="text" @click="delAuthor(a)">Delete</v-btn>
                </td>
              </tr>
            </tbody>
          </v-table>
        </div>
      </v-col>

      <v-col cols="12" md="6">
        <div class="bv-card pa-5 h-100">
          <div class="d-flex justify-space-between align-center mb-3">
            <h2 class="font-display text-h6 font-weight-bold">Categories ({{ categories.length }})</h2>
            <v-btn size="small" class="bv-btn-yellow" @click="openCat()">+ Add</v-btn>
          </div>
          <EmptyState v-if="!categories.length" title="No categories yet" message="Create reading worlds for your catalogue." />
          <v-table v-else class="bv-table" density="compact">
            <thead><tr><th>Name</th><th class="text-right">Action</th></tr></thead>
            <tbody>
              <tr v-for="c in categories" :key="c.id">
                <td><span class="bv-pill" :style="{ background: c.accentColor || '#E8DCFF', color: '#252525' }">{{ c.name }}</span></td>
                <td class="text-right text-no-wrap">
                  <v-btn size="x-small" variant="text" @click="openCat(c)">Edit</v-btn>
                  <v-btn size="x-small" color="error" variant="text" @click="delCat(c)">Delete</v-btn>
                </td>
              </tr>
            </tbody>
          </v-table>
        </div>
      </v-col>
    </v-row>

    <v-dialog v-model="aDialog" max-width="420">
      <div class="bv-card pa-6">
        <h3 class="font-display text-h6 font-weight-bold mb-3">{{ aEditId ? 'Edit Author' : 'New Author' }}</h3>
        <v-text-field v-model="aName" label="Author Name" class="mb-2" />
        <v-textarea v-model="aBio" label="Short Bio" rows="2" class="mb-2" />
        <div class="d-flex justify-end ga-2 mt-2">
          <v-btn variant="text" @click="aDialog = false">Cancel</v-btn>
          <v-btn class="bv-btn-primary" @click="saveAuthor">Save</v-btn>
        </div>
      </div>
    </v-dialog>

    <v-dialog v-model="cDialog" max-width="420">
      <div class="bv-card pa-6">
        <h3 class="font-display text-h6 font-weight-bold mb-3">{{ cEditId ? 'Edit Category' : 'New Category' }}</h3>
        <v-text-field v-model="cName" label="Category Name" class="mb-2" />
        <v-text-field v-model="cColor" label="Pastel Hex Color (e.g. #E8DCFF)" class="mb-2" />
        <div class="d-flex justify-end ga-2 mt-2">
          <v-btn variant="text" @click="cDialog = false">Cancel</v-btn>
          <v-btn class="bv-btn-yellow" @click="saveCat">Save</v-btn>
        </div>
      </div>
    </v-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '@/api/client'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

const ui = useUiStore()
const loading = ref(true)
const authors = ref([])
const categories = ref([])
const aDialog = ref(false)
const cDialog = ref(false)
const aEditId = ref(null)
const cEditId = ref(null)
const aName = ref('')
const aBio = ref('')
const cName = ref('')
const cColor = ref('#E8DCFF')

async function load() {
  loading.value = true
  try {
    const [a, c] = await Promise.all([api.get('/authors'), api.get('/categories')])
    authors.value = a.data
    categories.value = c.data
  } catch (e) { ui.error(e) } finally { loading.value = false }
}

function openAuthor(a = null) {
  aEditId.value = a?.id || null
  aName.value = a?.name || ''
  aBio.value = a?.bio || ''
  aDialog.value = true
}

function openCat(c = null) {
  cEditId.value = c?.id || null
  cName.value = c?.name || ''
  cColor.value = c?.accentColor || '#E8DCFF'
  cDialog.value = true
}

async function saveAuthor() {
  if (!aName.value.trim()) { ui.info('Author name is required.'); return }
  try {
    const payload = { name: aName.value.trim(), bio: aBio.value.trim() }
    if (aEditId.value) await api.put(`/authors/${aEditId.value}`, payload)
    else await api.post('/authors', payload)
    aDialog.value = false
    ui.success(aEditId.value ? 'Author updated!' : 'Author added!')
    await load()
  } catch (e) { ui.error(e) }
}

async function delAuthor(a) {
  if (!window.confirm(`Delete author "${a.name}"?`)) return
  try { await api.delete(`/authors/${a.id}`); ui.success('Author deleted'); await load() } catch (e) { ui.error(e) }
}

async function saveCat() {
  if (!cName.value.trim()) { ui.info('Category name is required.'); return }
  try {
    const payload = { name: cName.value.trim(), accentColor: cColor.value.trim() || '#E8DCFF', iconName: 'BookOpen' }
    if (cEditId.value) await api.put(`/categories/${cEditId.value}`, payload)
    else await api.post('/categories', payload)
    cDialog.value = false
    ui.success(cEditId.value ? 'Category updated!' : 'Category added!')
    await load()
  } catch (e) { ui.error(e) }
}

async function delCat(c) {
  if (!window.confirm(`Delete category "${c.name}"?`)) return
  try { await api.delete(`/categories/${c.id}`); ui.success('Category deleted'); await load() } catch (e) { ui.error(e) }
}

onMounted(load)
</script>
