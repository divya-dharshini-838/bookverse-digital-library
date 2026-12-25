<template>
  <div>
    <h1 class="font-display text-h4 font-weight-bold mb-1">Issue &amp; Return Desk</h1>
    <p class="text-body-2 mb-5" style="color: var(--bv-muted);">Fast barcode circulation counter for BookVerse staff.</p>
    <v-row class="mb-6">
      <v-col cols="12" md="6">
        <div class="bv-card pa-6 h-100">
          <h2 class="font-display text-h6 font-weight-bold mb-3">Issue a Book</h2>
          <v-form @submit.prevent="issue">
            <v-text-field v-model="issueForm.memberCode" label="Member Code (e.g. BV-STU-101)" class="mb-2" />
            <v-text-field v-model="issueForm.barcode" label="Copy Barcode (e.g. BV-1002)" class="mb-3" />
            <v-btn type="submit" class="bv-btn-primary" block size="large" :loading="submitting">Issue Copy</v-btn>
          </v-form>
        </div>
      </v-col>
      <v-col cols="12" md="6">
        <div class="bv-card pa-6 h-100">
          <h2 class="font-display text-h6 font-weight-bold mb-3">Quick Return</h2>
          <v-form @submit.prevent="quickReturn">
            <v-text-field v-model="returnBarcode" label="Scan or enter Copy Barcode" class="mb-3" />
            <v-btn type="submit" class="bv-btn-yellow" block size="large" :loading="submitting">Process Return</v-btn>
          </v-form>
        </div>
      </v-col>
    </v-row>

    <div class="bv-card pa-5">
      <div class="d-flex flex-wrap justify-space-between align-center ga-3 mb-4">
        <h2 class="font-display text-h6 font-weight-bold">Circulation Ledger ({{ loans.length }})</h2>
        <v-btn-toggle v-model="tab" mandatory density="compact" rounded="xl" color="primary" @update:model-value="load">
          <v-btn value="active">Active</v-btn>
          <v-btn value="overdue">Overdue</v-btn>
          <v-btn value="all">All History</v-btn>
        </v-btn-toggle>
      </div>

      <BookLoading v-if="loading" />
      <EmptyState v-else-if="!loans.length" :title="tab === 'overdue' ? 'No overdue books!' : 'No loans in this view'" message="Issue a copy above to see circulation activity here." />
      <div v-else class="overflow-x-auto">
        <v-table class="bv-table">
          <thead>
            <tr>
              <th>Barcode</th>
              <th>Book</th>
              <th>Reader</th>
              <th>Issued</th>
              <th>Due On</th>
              <th>Status</th>
              <th v-if="tab !== 'all'" class="text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="l in loans" :key="l.id">
              <td class="font-weight-bold text-no-wrap">{{ l.barcode }}</td>
              <td>{{ l.bookTitle }}</td>
              <td>{{ l.memberName }} <span class="text-caption text-no-wrap">({{ l.memberCode }})</span></td>
              <td class="text-no-wrap">{{ l.issuedOn }}</td>
              <td class="text-no-wrap">{{ l.dueOn }}</td>
              <td class="text-no-wrap">
                <v-chip
                  size="small"
                  :color="l.status === 'RETURNED' ? 'default' : l.status === 'LOST' ? 'error' : l.overdue ? 'error' : 'success'"
                  variant="tonal"
                >
                  {{ l.status === 'ACTIVE' && l.overdue ? `${l.daysOverdue}d late` : l.status }}
                </v-chip>
              </td>
              <td v-if="tab !== 'all'" class="text-right text-no-wrap">
                <v-btn v-if="l.status === 'ACTIVE'" size="x-small" class="bv-btn-primary mr-1" @click="returnLoan(l.id)">Return</v-btn>
                <v-btn v-if="l.status === 'ACTIVE'" size="x-small" variant="outlined" class="mr-1" @click="renewLoan(l.id)">Renew</v-btn>
                <v-btn v-if="l.status === 'ACTIVE'" size="x-small" color="error" variant="text" @click="lostLoan(l.id)">Lost</v-btn>
              </td>
            </tr>
          </tbody>
        </v-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import api from '@/api/client'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

const ui = useUiStore()
const tab = ref('active')
const loading = ref(true)
const submitting = ref(false)
const issueForm = reactive({ memberCode: '', barcode: '' })
const returnBarcode = ref('')
const loans = ref([])

async function load() {
  loading.value = true
  try {
    const endpoint = tab.value === 'overdue' ? '/loans/overdue' : tab.value === 'all' ? '/loans/all' : '/loans/active'
    const { data } = await api.get(endpoint, { params: { size: 100 } })
    loans.value = data.content
  } catch (e) { ui.error(e) } finally { loading.value = false }
}

async function issue() {
  if (!issueForm.memberCode.trim() || !issueForm.barcode.trim()) {
    ui.info('Enter both member code and copy barcode.')
    return
  }
  submitting.value = true
  try {
    const { data } = await api.post('/loans', issueForm)
    ui.success(`Issued ${data.barcode} to ${data.memberName}`)
    issueForm.barcode = ''
    await load()
  } catch (e) { ui.error(e) } finally { submitting.value = false }
}

async function quickReturn() {
  if (!returnBarcode.value.trim()) {
    ui.info('Enter a copy barcode to return.')
    return
  }
  submitting.value = true
  try {
    const { data } = await api.post('/loans/return-barcode', { barcode: returnBarcode.value.trim() })
    ui.success(`Returned ${data.barcode}!`)
    returnBarcode.value = ''
    await load()
  } catch (e) { ui.error(e) } finally { submitting.value = false }
}

async function returnLoan(id) {
  try { await api.post(`/loans/${id}/return`); ui.success('Book returned!'); await load() } catch (e) { ui.error(e) }
}
async function renewLoan(id) {
  try { await api.post(`/loans/${id}/renew`); ui.success('Loan renewed!'); await load() } catch (e) { ui.error(e) }
}
async function lostLoan(id) {
  try { await api.post(`/loans/${id}/lost`); ui.info('Marked lost & replacement fee added'); await load() } catch (e) { ui.error(e) }
}

onMounted(load)
</script>
