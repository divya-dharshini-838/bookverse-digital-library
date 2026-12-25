<template>
  <div>
    <div class="d-flex flex-wrap justify-space-between align-center ga-3 mb-5">
      <div>
        <h1 class="font-display text-h4 font-weight-bold">Manage Members</h1>
        <p class="text-body-2 mb-0" style="color: var(--bv-muted);">Search, filter by role, and activate or deactivate library accounts.</p>
      </div>
      <v-btn v-if="auth.isAdmin" class="bv-btn-primary" @click="dialog = true">+ Create Member</v-btn>
    </div>

    <div class="bv-card pa-4 mb-5">
      <v-row dense align="center">
        <v-col cols="12" md="5">
          <v-text-field v-model="q" label="Search name, email, or code..." hide-details clearable density="compact" @keyup.enter="load" />
        </v-col>
        <v-col cols="6" md="3">
          <v-select v-model="roleFilter" label="Role" :items="['All', 'STUDENT', 'FACULTY', 'LIBRARIAN', 'ADMIN']" hide-details density="compact" />
        </v-col>
        <v-col cols="6" md="2">
          <v-select v-model="statusFilter" label="Status" :items="['All', 'Active', 'Inactive']" hide-details density="compact" />
        </v-col>
        <v-col cols="12" md="2">
          <v-btn class="bv-btn-yellow" block @click="load">Filter</v-btn>
        </v-col>
      </v-row>
    </div>

    <BookLoading v-if="loading" />
    <EmptyState v-else-if="!members.length" title="No members match" message="Try clearing your search or role filters." />

    <div v-else class="bv-card overflow-hidden">
      <div class="overflow-x-auto">
        <v-table class="bv-table">
          <thead><tr><th>Code</th><th>Name &amp; Email</th><th>Department</th><th>Role</th><th>Status</th><th class="text-right">Action</th></tr></thead>
          <tbody>
            <tr v-for="m in members" :key="m.id">
              <td class="font-weight-bold text-no-wrap">{{ m.memberCode }}</td>
              <td>
                <div class="d-flex align-center ga-3">
                  <v-avatar :color="m.avatarColor || '#34265C'" size="32">
                    <span class="text-caption font-weight-bold text-white">{{ (m.fullName || 'M')[0] }}</span>
                  </v-avatar>
                  <div>
                    <div class="font-weight-bold">{{ m.fullName }}</div>
                    <div class="text-caption" style="color: var(--bv-muted);">{{ m.email }}</div>
                  </div>
                </div>
              </td>
              <td>{{ m.department }}</td>
              <td><span class="bv-pill" :style="roleStyle(m.role)">{{ m.role }}</span></td>
              <td><v-chip size="small" :color="m.active ? 'success' : 'warning'" variant="tonal">{{ m.active ? 'Active' : 'Inactive' }}</v-chip></td>
              <td class="text-right">
                <v-btn size="small" variant="text" :color="m.active ? 'error' : 'success'" @click="toggle(m)">
                  {{ m.active ? 'Deactivate' : 'Activate' }}
                </v-btn>
              </td>
            </tr>
          </tbody>
        </v-table>
      </div>
    </div>

    <v-dialog v-model="dialog" max-width="460">
      <div class="bv-card pa-6">
        <h3 class="font-display text-h6 font-weight-bold mb-3">Create Member</h3>
        <v-form @submit.prevent="create">
          <v-text-field v-model="form.memberCode" label="Member Code (e.g. BV-STU-205)" class="mb-2" />
          <v-text-field v-model="form.fullName" label="Full Name" class="mb-2" />
          <v-text-field v-model="form.email" label="Email" type="email" class="mb-2" />
          <v-text-field v-model="form.department" label="Department" class="mb-2" />
          <v-select v-model="form.role" :items="['STUDENT','FACULTY','LIBRARIAN','ADMIN']" label="Role" class="mb-2" />
          <v-text-field v-model="form.password" label="Password" type="password" class="mb-3" />
          <div class="d-flex justify-end ga-2">
            <v-btn variant="text" @click="dialog = false">Cancel</v-btn>
            <v-btn type="submit" class="bv-btn-primary" :loading="creating">Create</v-btn>
          </div>
        </v-form>
      </div>
    </v-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import BookLoading from '@/components/BookLoading.vue'
import EmptyState from '@/components/EmptyState.vue'

const auth = useAuthStore()
const ui = useUiStore()
const loading = ref(true)
const creating = ref(false)
const members = ref([])
const dialog = ref(false)
const q = ref('')
const roleFilter = ref('All')
const statusFilter = ref('All')
const form = reactive({ memberCode: '', fullName: '', email: '', department: '', role: 'STUDENT', password: '' })

function roleStyle(role) {
  if (role === 'ADMIN') return { background: '#34265C', color: '#F9C74F' }
  if (role === 'LIBRARIAN') return { background: '#FF9874', color: '#252525' }
  if (role === 'FACULTY') return { background: '#CDEBFF', color: '#214B70' }
  return { background: '#CDEFD5', color: '#1D5B34' }
}

async function load() {
  loading.value = true
  try {
    const params = {
      size: 100,
      q: q.value || undefined,
      role: roleFilter.value !== 'All' ? roleFilter.value : undefined,
      active: statusFilter.value === 'Active' ? true : statusFilter.value === 'Inactive' ? false : undefined
    }
    const { data } = await api.get('/members', { params })
    members.value = data.content
  } catch (e) { ui.error(e) } finally { loading.value = false }
}

async function toggle(m) {
  try {
    await api.patch(`/members/${m.id}/status`, { active: !m.active })
    ui.success(`${m.fullName} is now ${!m.active ? 'active' : 'inactive'}`)
    await load()
  } catch (e) { ui.error(e) }
}

async function create() {
  if (!form.memberCode || !form.fullName || !form.email || !form.password) {
    ui.info('Please fill in all required fields.')
    return
  }
  creating.value = true
  try {
    await api.post('/members', form)
    ui.success('Member created!')
    Object.assign(form, { memberCode: '', fullName: '', email: '', department: '', role: 'STUDENT', password: '' })
    dialog.value = false
    await load()
  } catch (e) { ui.error(e) } finally { creating.value = false }
}

watch([roleFilter, statusFilter], load)
onMounted(load)
</script>
