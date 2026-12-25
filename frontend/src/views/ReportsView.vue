<template>
  <div>
    <div class="d-flex flex-wrap justify-space-between align-center ga-3 mb-5">
      <div>
        <h1 class="font-display text-h4 font-weight-bold mb-1">Reports &amp; Analytics</h1>
        <p class="text-body-2 mb-0" style="color: var(--bv-muted);">Live collection metrics, top titles, and overdue exports.</p>
      </div>
      <div class="d-flex flex-wrap ga-2" v-if="stats">
        <v-btn size="small" class="bv-btn-yellow" @click="exportTopBooks">Export Top Titles CSV</v-btn>
        <v-btn size="small" class="bv-btn-peach" @click="exportOverdue" :disabled="!overdue.length">Export Overdue CSV</v-btn>
      </div>
    </div>

    <BookLoading v-if="loading" />

    <template v-else>
      <v-row class="mb-6" v-if="stats">
        <v-col cols="12" md="6">
          <div class="bv-card pa-5 h-100">
            <h2 class="font-display text-h6 font-weight-bold mb-3">Books by Department</h2>
            <div style="height: 240px;"><Bar :data="deptChart" :options="barOpts" /></div>
          </div>
        </v-col>
        <v-col cols="12" md="6">
          <div class="bv-card pa-5 h-100">
            <h2 class="font-display text-h6 font-weight-bold mb-3">Most Borrowed Titles</h2>
            <v-table class="bv-table" density="compact">
              <thead><tr><th>Title</th><th>Dept</th><th class="text-right">Loans</th></tr></thead>
              <tbody>
                <tr v-for="t in stats.topBooks" :key="t.bookId">
                  <td class="font-weight-bold">{{ t.title }}</td>
                  <td>{{ t.department }}</td>
                  <td class="text-right font-weight-bold">{{ t.borrowCount }}</td>
                </tr>
              </tbody>
            </v-table>
          </div>
        </v-col>
      </v-row>
      <div class="bv-card pa-5">
        <h2 class="font-display text-h6 font-weight-bold mb-3">Overdue Books ({{ overdue.length }})</h2>
        <div v-if="overdue.length" class="overflow-x-auto">
          <v-table class="bv-table">
            <thead><tr><th>Reader</th><th>Book</th><th>Barcode</th><th>Due On</th><th>Days Late</th></tr></thead>
            <tbody>
              <tr v-for="l in overdue" :key="l.id">
                <td>{{ l.memberName }} ({{ l.memberCode }})</td>
                <td class="font-weight-bold">{{ l.bookTitle }}</td>
                <td class="text-no-wrap">{{ l.barcode }}</td>
                <td class="text-no-wrap">{{ l.dueOn }}</td>
                <td><v-chip size="small" color="error" variant="tonal">{{ l.daysOverdue }}d</v-chip></td>
              </tr>
            </tbody>
          </v-table>
        </div>
        <EmptyState v-else title="No overdue books!" message="Everyone returned their stories on time." />
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Bar } from 'vue-chartjs'
import { Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale } from 'chart.js'
import api from '@/api/client'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale)

const ui = useUiStore()
const loading = ref(true)
const stats = ref(null)
const overdue = ref([])

const deptChart = computed(() => {
  const m = stats.value?.booksByDepartment || {}
  return { labels: Object.keys(m), datasets: [{ label: 'Books', data: Object.values(m), backgroundColor: '#34265C', borderRadius: 8 }] }
})
const barOpts = { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }

function downloadCsv(filename, rows) {
  const escape = (v) => `"${String(v ?? '').replace(/"/g, '""')}"`
  const csv = rows.map((r) => r.map(escape).join(',')).join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
  ui.success(`Downloaded ${filename}`)
}

function exportTopBooks() {
  const rows = [['Title', 'Department', 'Loans'], ...(stats.value?.topBooks || []).map((t) => [t.title, t.department, t.borrowCount])]
  downloadCsv('bookverse-top-titles.csv', rows)
}

function exportOverdue() {
  const rows = [['Member', 'Code', 'Book', 'Barcode', 'Due On', 'Days Late'], ...overdue.value.map((l) => [l.memberName, l.memberCode, l.bookTitle, l.barcode, l.dueOn, l.daysOverdue])]
  downloadCsv('bookverse-overdue-loans.csv', rows)
}

onMounted(async () => {
  loading.value = true
  try {
    const [s, o] = await Promise.all([api.get('/stats'), api.get('/loans/overdue', { params: { size: 100 } })])
    stats.value = s.data
    overdue.value = o.data.content
  } catch (e) { ui.error(e) } finally { loading.value = false }
})
</script>
