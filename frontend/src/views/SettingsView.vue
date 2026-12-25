<template>
  <div>
    <h1 class="font-display text-h4 font-weight-bold mb-1">Settings &amp; Loan Policies</h1>
    <p class="text-body-2 mb-5" style="color: var(--bv-muted);">Configure borrowing duration, copy limits, overdue fine rates, and renewal rules per role.</p>
    <BookLoading v-if="loading" />
    <v-row v-else>
      <v-col v-for="p in policies" :key="p.memberRole" cols="12" md="6">
        <div class="bv-card bv-card-hover pa-6">
          <div class="d-flex justify-space-between align-center mb-4">
            <h2 class="font-display text-h6 font-weight-bold">{{ p.memberRole }} Policy</h2>
            <span class="bv-pill" style="background: #F9C74F; color: #252525;">Active</span>
          </div>
          <v-row dense>
            <v-col cols="6"><v-text-field v-model.number="p.loanDays" label="Loan Days" type="number" min="1" /></v-col>
            <v-col cols="6"><v-text-field v-model.number="p.maxBooks" label="Max Books" type="number" min="1" /></v-col>
            <v-col cols="6"><v-text-field v-model.number="p.finePerDay" label="Fine / Day (₹)" type="number" min="0" step="0.5" /></v-col>
            <v-col cols="6"><v-text-field v-model.number="p.maxRenewals" label="Max Renewals" type="number" min="0" /></v-col>
          </v-row>
          <v-btn class="bv-btn-primary mt-2" :loading="savingRole === p.memberRole" @click="save(p)">Save Policy</v-btn>
        </div>
      </v-col>
    </v-row>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import api from '@/api/client'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
const ui = useUiStore()
const loading = ref(true)
const savingRole = ref('')
const policies = ref([])
onMounted(async () => {
  try {
    const { data } = await api.get('/policies')
    policies.value = data
  } catch (e) { ui.error(e) } finally { loading.value = false }
})
async function save(p) {
  savingRole.value = p.memberRole
  try {
    await api.put(`/policies/${p.memberRole}`, { loanDays: p.loanDays, maxBooks: p.maxBooks, finePerDay: p.finePerDay, maxRenewals: p.maxRenewals })
    ui.success(`${p.memberRole} policy saved!`)
  } catch (e) { ui.error(e) } finally { savingRole.value = '' }
}
</script>
