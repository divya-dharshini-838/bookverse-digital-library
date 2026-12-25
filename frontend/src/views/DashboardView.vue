<template>
  <div>
    <BookLoading v-if="loading" />

    <!-- STUDENT DASHBOARD -->
    <template v-else-if="auth.isStudent">
      <div class="bv-card pa-6 mb-6 d-flex flex-wrap align-center justify-space-between ga-4" style="background: #E8DCFF;">
        <div>
          <span class="bv-pill mb-2" style="background: #34265C; color: #F9C74F;">Student Corner</span>
          <h1 class="font-display text-h4 font-weight-bold" style="color: #34265C;">Hey, {{ firstName }}! Happy reading!</h1>
          <p class="text-body-2 mb-4" style="color: #4E4566;">{{ auth.user?.department }} · {{ myActive.length }} borrowed book(s) · {{ myRes.length }} reservation(s)</p>
          <div class="d-flex flex-wrap ga-2">
            <v-text-field
              v-model="quickQuery"
              placeholder="Quick search books..."
              hide-details
              density="compact"
              bg-color="white"
              style="min-width: 240px; max-width: 300px;"
              @keyup.enter="goSearch"
            />
            <v-btn class="bv-btn-primary" @click="goSearch">Search</v-btn>
          </div>
        </div>
        <StudentLaptop :width="190" class="d-none d-sm-block" />
      </div>

      <v-row class="mb-6">
        <v-col cols="12" sm="6" md="3">
          <div class="bv-card pa-5" style="background: #CDEBFF;">
            <div class="text-caption font-weight-bold" style="color: #214B70;">BORROWED NOW</div>
            <div class="font-display text-h3 font-weight-bold" style="color: #34265C;">{{ myActive.length }}</div>
          </div>
        </v-col>
        <v-col cols="12" sm="6" md="3">
          <div class="bv-card pa-5" style="background: #F9C74F;">
            <div class="text-caption font-weight-bold" style="color: #4F3A00;">OVERDUE</div>
            <div class="font-display text-h3 font-weight-bold" style="color: #252525;">{{ myOverdue }}</div>
          </div>
        </v-col>
        <v-col cols="12" sm="6" md="3">
          <div class="bv-card pa-5" style="background: #CDEFD5;">
            <div class="text-caption font-weight-bold" style="color: #1D5B34;">RESERVATIONS</div>
            <div class="font-display text-h3 font-weight-bold" style="color: #252525;">{{ myRes.length }}</div>
          </div>
        </v-col>
        <v-col cols="12" sm="6" md="3">
          <div class="bv-card pa-5" style="background: #FF9874;">
            <div class="text-caption font-weight-bold" style="color: #5C1F0A;">UNPAID FINES</div>
            <div class="font-display text-h3 font-weight-bold" style="color: #252525;">₹{{ myUnpaid.toFixed(0) }}</div>
          </div>
        </v-col>
      </v-row>

      <v-row class="mb-6">
        <v-col cols="12" lg="7">
          <div class="bv-card pa-5 h-100">
            <h2 class="font-display text-h6 font-weight-bold mb-3">Upcoming Due Dates</h2>
            <v-table class="bv-table" v-if="myActive.length">
              <thead><tr><th>Book</th><th>Due On</th><th>Status</th><th class="text-right">Action</th></tr></thead>
              <tbody>
                <tr v-for="l in myActive" :key="l.id">
                  <td class="font-weight-bold">
                    <router-link :to="`/catalogue/${l.bookId}`" class="text-decoration-none" style="color: inherit;">{{ l.bookTitle }}</router-link>
                  </td>
                  <td class="text-no-wrap">{{ l.dueOn }}</td>
                  <td><v-chip size="small" :color="l.overdue ? 'error' : 'success'" variant="tonal">{{ l.overdue ? `${l.daysOverdue}d late` : 'On track' }}</v-chip></td>
                  <td class="text-right text-no-wrap">
                    <v-btn size="x-small" variant="outlined" :loading="renewingId === l.id" @click="renewMyLoan(l.id)">Renew</v-btn>
                  </td>
                </tr>
              </tbody>
            </v-table>
            <EmptyState v-else title="All caught up!" message="Borrow a book from the catalogue to see it here." />
          </div>
        </v-col>
        <v-col cols="12" lg="5">
          <div class="bv-card pa-5 h-100">
            <h2 class="font-display text-h6 font-weight-bold mb-3">Recent Activity</h2>
            <div v-for="l in myLoans.slice(0, 4)" :key="l.id" class="d-flex justify-space-between align-center py-2" style="border-bottom: 1px dashed var(--bv-border);">
              <div>
                <div class="font-weight-bold text-body-2">{{ l.bookTitle }}</div>
                <div class="text-caption" style="color: var(--bv-muted);">{{ l.status }} · Issued {{ l.issuedOn }}</div>
              </div>
              <v-chip size="x-small" variant="tonal">{{ l.status }}</v-chip>
            </div>
          </div>
        </v-col>
      </v-row>

      <h2 class="font-display text-h5 font-weight-bold mb-4">Recommended for You</h2>
      <v-row>
        <v-col v-for="b in recommended.slice(0, 4)" :key="b.id" cols="12" sm="6" md="3">
          <BookCard :book="b" @select="() => router.push(`/catalogue/${b.id}`)" />
        </v-col>
      </v-row>
    </template>

    <!-- FACULTY DASHBOARD -->
    <template v-else-if="auth.isFaculty">
      <div class="bv-card pa-6 mb-6 d-flex flex-wrap align-center justify-space-between ga-4" style="background: #CDEBFF;">
        <div>
          <span class="bv-pill mb-2" style="background: #34265C; color: #FFF8E7;">Faculty Workspace</span>
          <h1 class="font-display text-h4 font-weight-bold" style="color: #34265C;">Welcome, {{ auth.user?.fullName }}</h1>
          <p class="text-body-2 mb-0" style="color: #214B70;">Department of {{ auth.user?.department }} · Academic Borrowing &amp; Curated Texts</p>
        </div>
        <ReadingUnderTree :width="210" class="d-none d-sm-block" />
      </div>

      <v-row class="mb-6">
        <v-col cols="12" md="4">
          <div class="bv-card pa-5"><div class="text-caption font-weight-bold" style="color: var(--bv-muted);">ACTIVE LOANS</div><div class="font-display text-h3 font-weight-bold">{{ myActive.length }}</div></div>
        </v-col>
        <v-col cols="12" md="4">
          <div class="bv-card pa-5"><div class="text-caption font-weight-bold" style="color: var(--bv-muted);">RESERVATIONS</div><div class="font-display text-h3 font-weight-bold">{{ myRes.length }}</div></div>
        </v-col>
        <v-col cols="12" md="4">
          <div class="bv-card pa-5"><div class="text-caption font-weight-bold" style="color: var(--bv-muted);">DEPARTMENT TITLES</div><div class="font-display text-h3 font-weight-bold">{{ deptBooks.length }}</div></div>
        </v-col>
      </v-row>

      <div class="bv-card pa-5 mb-6">
        <h2 class="font-display text-h6 font-weight-bold mb-3">My Academic Loans &amp; Due Dates</h2>
        <v-table class="bv-table" v-if="myActive.length">
          <thead><tr><th>Title</th><th>Barcode</th><th>Issued</th><th>Due Date</th><th class="text-right">Action</th></tr></thead>
          <tbody>
            <tr v-for="l in myActive" :key="l.id">
              <td class="font-weight-bold">
                <router-link :to="`/catalogue/${l.bookId}`" class="text-decoration-none" style="color: inherit;">{{ l.bookTitle }}</router-link>
              </td>
              <td class="text-no-wrap">{{ l.barcode }}</td>
              <td class="text-no-wrap">{{ l.issuedOn }}</td>
              <td class="text-no-wrap"><v-chip size="small" :color="l.overdue ? 'error' : 'success'" variant="tonal">{{ l.dueOn }}</v-chip></td>
              <td class="text-right text-no-wrap">
                <v-btn size="x-small" variant="outlined" :loading="renewingId === l.id" @click="renewMyLoan(l.id)">Renew</v-btn>
              </td>
            </tr>
          </tbody>
        </v-table>
        <EmptyState v-else title="No active loans" message="Explore department-wise books below." />
      </div>

      <h2 class="font-display text-h5 font-weight-bold mb-4">{{ auth.user?.department }} Catalogue</h2>
      <v-row>
        <v-col v-for="b in deptBooks.slice(0, 4)" :key="b.id" cols="12" sm="6" md="3">
          <BookCard :book="b" @select="() => router.push(`/catalogue/${b.id}`)" />
        </v-col>
      </v-row>
    </template>

    <!-- LIBRARIAN & ADMIN DASHBOARD -->
    <template v-else-if="stats">
      <div class="bv-card pa-6 mb-6 d-flex flex-wrap align-center justify-space-between ga-4" :style="auth.isAdmin ? 'background:#34265C;color:#FFF8E7;' : 'background:#CDEFD5;color:#252525;'">
        <div>
          <span class="bv-pill mb-2" style="background: #F9C74F; color: #252525;">{{ auth.isAdmin ? 'Admin Control Room' : 'Librarian Desk' }}</span>
          <h1 class="font-display text-h4 font-weight-bold">Welcome back, {{ auth.user?.fullName }}!</h1>
          <p class="text-body-2 mb-4" style="opacity: 0.85;">Live library metrics from MySQL · {{ stats.availableCopies }} of {{ stats.totalCopies }} copies on shelf right now.</p>
          <div class="d-flex flex-wrap ga-2">
            <v-btn class="bv-btn-yellow" to="/circulation">Issue / Return Desk</v-btn>
            <v-btn class="bv-btn-peach" to="/manage/books">Add New Book</v-btn>
          </div>
        </div>
        <LibrarianShelf :width="210" class="d-none d-sm-block" />
      </div>

      <v-row class="mb-6">
        <v-col cols="12" sm="6" lg="3">
          <div class="bv-card pa-5" style="background: #E8DCFF;">
            <div class="text-caption font-weight-bold" style="color: #34265C;">TOTAL BOOKS</div>
            <div class="font-display text-h3 font-weight-bold" style="color: #34265C;">{{ stats.totalBooks }}</div>
            <div class="text-caption" style="color: #4E4566;">{{ stats.totalCopies }} physical copies</div>
          </div>
        </v-col>
        <v-col cols="12" sm="6" lg="3">
          <div class="bv-card pa-5" style="background: #CDEBFF;">
            <div class="text-caption font-weight-bold" style="color: #214B70;">MEMBERS</div>
            <div class="font-display text-h3 font-weight-bold" style="color: #252525;">{{ stats.totalMembers }}</div>
            <div class="text-caption" style="color: #214B70;">{{ stats.activeReservations }} reservation(s)</div>
          </div>
        </v-col>
        <v-col cols="12" sm="6" lg="3">
          <div class="bv-card pa-5" style="background: #F9C74F;">
            <div class="text-caption font-weight-bold" style="color: #4F3A00;">ACTIVE / OVERDUE</div>
            <div class="font-display text-h3 font-weight-bold" style="color: #252525;">{{ stats.activeLoans }} / {{ stats.overdueLoans }}</div>
            <div class="text-caption" style="color: #4F3A00;">Live circulation count</div>
          </div>
        </v-col>
        <v-col cols="12" sm="6" lg="3">
          <div class="bv-card pa-5" style="background: #FF9874;">
            <div class="text-caption font-weight-bold" style="color: #5C1F0A;">FINES (UNPAID / PAID)</div>
            <div class="font-display text-h4 font-weight-bold" style="color: #252525;">₹{{ Number(stats.unpaidFines).toFixed(0) }} / ₹{{ Number(stats.collectedFines).toFixed(0) }}</div>
            <div class="text-caption" style="color: #5C1F0A;">Fine ledger total</div>
          </div>
        </v-col>
      </v-row>

      <v-row class="mb-6">
        <v-col cols="12" md="6">
          <div class="bv-card pa-5 h-100">
            <h2 class="font-display text-h6 font-weight-bold mb-3">Books by Category</h2>
            <div style="height: 250px;"><Doughnut :data="catChart" :options="doughnutOpts" /></div>
          </div>
        </v-col>
        <v-col cols="12" md="6">
          <div class="bv-card pa-5 h-100">
            <h2 class="font-display text-h6 font-weight-bold mb-3">Copy Inventory Status</h2>
            <div style="height: 250px;"><Bar :data="statusChart" :options="barOpts" /></div>
          </div>
        </v-col>
      </v-row>

      <div class="bv-card pa-5">
        <div class="d-flex justify-space-between align-center mb-3">
          <h2 class="font-display text-h6 font-weight-bold">Recently Added Books</h2>
          <v-btn variant="text" to="/manage/books" class="font-weight-bold">Manage All →</v-btn>
        </div>
        <v-row>
          <v-col v-for="b in stats.recentBooks.slice(0, 4)" :key="b.id" cols="12" sm="6" md="3">
            <BookCard :book="b" @select="() => router.push(`/catalogue/${b.id}`)" />
          </v-col>
        </v-row>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Doughnut, Bar } from 'vue-chartjs'
import { Chart as ChartJS, Title, Tooltip, Legend, ArcElement, BarElement, CategoryScale, LinearScale } from 'chart.js'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import BookCard from '@/components/BookCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import StudentLaptop from '@/components/illustrations/StudentLaptop.vue'
import ReadingUnderTree from '@/components/illustrations/ReadingUnderTree.vue'
import LibrarianShelf from '@/components/illustrations/LibrarianShelf.vue'

ChartJS.register(Title, Tooltip, Legend, ArcElement, BarElement, CategoryScale, LinearScale)

const auth = useAuthStore()
const ui = useUiStore()
const router = useRouter()
const loading = ref(true)
const renewingId = ref(null)
const quickQuery = ref('')
const stats = ref(null)
const myLoans = ref([])
const myRes = ref([])
const myFines = ref([])
const recommended = ref([])
const deptBooks = ref([])

const firstName = computed(() => (auth.user?.fullName || 'Friend').split(' ')[0])
const myActive = computed(() => myLoans.value.filter((l) => l.status === 'ACTIVE'))
const myOverdue = computed(() => myActive.value.filter((l) => l.overdue).length)
const myUnpaid = computed(() => myFines.value.filter((f) => !f.paid).reduce((s, f) => s + Number(f.amount), 0))

const catChart = computed(() => {
  const m = stats.value?.booksByCategory || {}
  return {
    labels: Object.keys(m),
    datasets: [{ data: Object.values(m), backgroundColor: ['#34265C', '#F9C74F', '#FF9874', '#4A89C7', '#2D8A56', '#8E6FC7', '#5D8AA8', '#E0724C'], borderColor: '#FFFFFF', borderWidth: 2 }]
  }
})
const statusChart = computed(() => {
  const m = stats.value?.copiesByStatus || {}
  return {
    labels: Object.keys(m),
    datasets: [{ label: 'Copies', data: Object.values(m), backgroundColor: ['#2D8A56', '#34265C', '#F9C74F', '#FF9874', '#D1495B'], borderRadius: 10 }]
  }
})
const doughnutOpts = { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'right' } } }
const barOpts = { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }

function goSearch() { router.push({ path: '/catalogue', query: { q: quickQuery.value || undefined } }) }

async function renewMyLoan(id) {
  renewingId.value = id
  try {
    await api.post(`/loans/${id}/renew`)
    const { data } = await api.get('/me/loans')
    myLoans.value = data
    ui.success('Loan renewed successfully!')
  } catch (err) {
    ui.error(err)
  } finally {
    renewingId.value = null
  }
}

onMounted(async () => {
  loading.value = true
  try {
    if (auth.isStaff) {
      const { data } = await api.get('/stats')
      stats.value = data
    } else {
      const [l, r, f, b] = await Promise.all([
        api.get('/me/loans'),
        api.get('/me/reservations'),
        api.get('/me/fines'),
        api.get('/books', { params: { size: 8, department: auth.isFaculty ? auth.user?.department : undefined } })
      ])
      myLoans.value = l.data
      myRes.value = r.data
      myFines.value = f.data
      recommended.value = b.data.content
      deptBooks.value = b.data.content
    }
  } catch (err) { ui.error(err) } finally { loading.value = false }
})
</script>
