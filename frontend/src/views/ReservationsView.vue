<template>
  <div>
    <h1 class="font-display text-h4 font-weight-bold mb-1">{{ auth.isStaff ? 'Reservations Queue' : 'My Reservations' }}</h1>
    <p class="text-body-2 mb-5" style="color: var(--bv-muted);">First-come, first-served hold queue for popular titles.</p>
    <div class="bv-card pa-5">
      <BookLoading v-if="loading" />
      <div v-else-if="items.length" class="overflow-x-auto">
        <v-table class="bv-table">
          <thead><tr><th>Book</th><th v-if="auth.isStaff">Reader</th><th>Status</th><th>Hold Until</th><th class="text-right">Action</th></tr></thead>
          <tbody>
            <tr v-for="r in items" :key="r.id">
              <td class="font-weight-bold">
                <router-link :to="`/catalogue/${r.bookId}`" class="text-decoration-none" style="color: inherit;">
                  {{ r.bookTitle }}
                </router-link>
              </td>
              <td v-if="auth.isStaff">{{ r.memberName }} ({{ r.memberCode }})</td>
              <td><v-chip size="small" :color="r.status === 'HELD' ? 'success' : r.status === 'WAITING' ? 'warning' : 'default'" variant="tonal">{{ r.status }}</v-chip></td>
              <td class="text-no-wrap">{{ r.holdUntil || 'Waiting' }}</td>
              <td class="text-right">
                <v-btn v-if="r.status === 'WAITING' || r.status === 'HELD'" size="small" color="error" variant="text" @click="cancel(r.id)">Cancel</v-btn>
              </td>
            </tr>
          </tbody>
        </v-table>
      </div>
      <EmptyState v-else title="No reservations yet!" message="Waitlisted books will appear right here." />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

const auth = useAuthStore()
const ui = useUiStore()
const loading = ref(true)
const items = ref([])

async function load() {
  loading.value = true
  try {
    const { data } = await api.get(auth.isStaff ? '/reservations' : '/me/reservations')
    items.value = data
  } catch (e) { ui.error(e) } finally { loading.value = false }
}

async function cancel(id) {
  try { await api.delete(`/reservations/${id}`); ui.success('Reservation cancelled'); await load() } catch (e) { ui.error(e) }
}

onMounted(load)
</script>
