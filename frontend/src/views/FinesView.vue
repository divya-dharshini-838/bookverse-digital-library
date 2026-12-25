<template>
  <div>
    <div class="d-flex flex-wrap justify-space-between align-center ga-3 mb-5">
      <div>
        <h1 class="font-display text-h4 font-weight-bold mb-1">Fines &amp; Receipts</h1>
        <p class="text-body-2 mb-0" style="color: var(--bv-muted);">Transparent overdue fine tracking with receipt numbers.</p>
      </div>
      <v-btn-toggle v-if="auth.isStaff" v-model="filterMode" mandatory density="compact" rounded="xl" color="primary" @update:model-value="load">
        <v-btn value="all">All Ledger</v-btn>
        <v-btn value="unpaid">Unpaid Only</v-btn>
      </v-btn-toggle>
    </div>

    <v-row class="mb-5" v-if="!loading && fines.length">
      <v-col cols="12" sm="4">
        <div class="bv-card pa-4" style="background: #FF9874;">
          <div class="text-caption font-weight-bold" style="color: #5C1F0A;">UNPAID TOTAL</div>
          <div class="font-display text-h4 font-weight-bold" style="color: #252525;">₹{{ unpaidTotal.toFixed(2) }}</div>
        </div>
      </v-col>
      <v-col cols="12" sm="4">
        <div class="bv-card pa-4" style="background: #CDEFD5;">
          <div class="text-caption font-weight-bold" style="color: #1D5B34;">COLLECTED / PAID</div>
          <div class="font-display text-h4 font-weight-bold" style="color: #252525;">₹{{ paidTotal.toFixed(2) }}</div>
        </div>
      </v-col>
      <v-col cols="12" sm="4">
        <div class="bv-card pa-4" style="background: #E8DCFF;">
          <div class="text-caption font-weight-bold" style="color: #34265C;">RECORDS</div>
          <div class="font-display text-h4 font-weight-bold" style="color: #34265C;">{{ fines.length }}</div>
        </div>
      </v-col>
    </v-row>

    <div class="bv-card pa-5">
      <BookLoading v-if="loading" />
      <div v-else-if="fines.length" class="overflow-x-auto">
        <v-table class="bv-table">
          <thead>
            <tr>
              <th v-if="auth.isStaff">Reader</th>
              <th>Book</th>
              <th>Reason</th>
              <th>Amount</th>
              <th>Status</th>
              <th>Receipt</th>
              <th v-if="auth.isStaff" class="text-right">Action</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="f in fines" :key="f.id">
              <td v-if="auth.isStaff">{{ f.memberName }} ({{ f.memberCode }})</td>
              <td class="font-weight-bold">{{ f.bookTitle }}</td>
              <td>{{ f.reason }}</td>
              <td class="font-weight-bold text-no-wrap">₹{{ Number(f.amount).toFixed(2) }}</td>
              <td><v-chip size="small" :color="f.paid ? 'success' : 'error'" variant="tonal">{{ f.paid ? 'PAID' : 'UNPAID' }}</v-chip></td>
              <td class="text-no-wrap">{{ f.receiptNo || '—' }}</td>
              <td v-if="auth.isStaff" class="text-right">
                <v-btn v-if="!f.paid" size="small" class="bv-btn-yellow" @click="openPay(f)">Record Payment</v-btn>
              </td>
            </tr>
          </tbody>
        </v-table>
        <div v-if="!auth.isStaff && unpaidTotal > 0" class="mt-4 pa-3 rounded-xl text-caption font-weight-bold" style="background: rgba(249,199,79,0.22); color: var(--bv-charcoal);">
          To settle an unpaid fine, please visit the BookVerse Circulation Desk with your Member ID (<strong>{{ auth.user?.memberCode }}</strong>).
        </div>
      </div>
      <EmptyState v-else title="Zero fines! Gold star!" message="Every book is on time and accounted for." />
    </div>

    <v-dialog v-model="dialog" max-width="400">
      <div class="bv-card pa-6">
        <h3 class="font-display text-h6 font-weight-bold mb-3">Record Payment</h3>
        <p class="text-body-2 mb-3" style="color: var(--bv-muted);">
          Collecting <strong>₹{{ Number(activeFine?.amount || 0).toFixed(2) }}</strong> for {{ activeFine?.bookTitle }}.
        </p>
        <v-text-field v-model="receiptNo" label="Receipt Number" class="mb-3" />
        <div class="d-flex justify-end ga-2">
          <v-btn variant="text" @click="dialog = false">Cancel</v-btn>
          <v-btn class="bv-btn-primary" @click="pay">Confirm Paid</v-btn>
        </div>
      </div>
    </v-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

const auth = useAuthStore()
const ui = useUiStore()
const loading = ref(true)
const filterMode = ref('all')
const fines = ref([])
const dialog = ref(false)
const activeFine = ref(null)
const receiptNo = ref('')

const unpaidTotal = computed(() => fines.value.filter((f) => !f.paid).reduce((s, f) => s + Number(f.amount), 0))
const paidTotal = computed(() => fines.value.filter((f) => f.paid).reduce((s, f) => s + Number(f.amount), 0))

async function load() {
  loading.value = true
  try {
    const url = auth.isStaff ? (filterMode.value === 'unpaid' ? '/fines/unpaid' : '/fines') : '/me/fines'
    const { data } = await api.get(url)
    fines.value = data
  } catch (e) { ui.error(e) } finally { loading.value = false }
}

function openPay(f) {
  activeFine.value = f
  receiptNo.value = `BV-RCP-${String(f.id).padStart(4, '0')}`
  dialog.value = true
}

async function pay() {
  if (!receiptNo.value.trim()) { ui.info('Receipt number is required.'); return }
  try {
    await api.post(`/fines/${activeFine.value.id}/pay`, { receiptNo: receiptNo.value.trim() })
    ui.success('Payment recorded!')
    dialog.value = false
    await load()
  } catch (e) { ui.error(e) }
}

onMounted(load)
</script>
