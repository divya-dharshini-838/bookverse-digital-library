<template>
  <div>
    <h1 class="font-display text-h4 font-weight-bold mb-5">My Profile</h1>
    <v-row>
      <v-col cols="12" md="6">
        <div class="bv-card pa-6">
          <div class="d-flex align-center ga-4 mb-4">
            <v-avatar :color="auth.user?.avatarColor || '#34265C'" size="60">
              <span class="font-display text-h5 font-weight-bold text-white">{{ (auth.user?.fullName || 'B')[0] }}</span>
            </v-avatar>
            <div>
              <div class="font-display text-h5 font-weight-bold">{{ auth.user?.fullName }}</div>
              <div class="text-caption font-weight-bold" style="color: var(--bv-muted);">{{ auth.role }} · {{ auth.user?.memberCode }}</div>
            </div>
          </div>
          <div class="py-2"><strong>Email:</strong> {{ auth.user?.email }}</div>
          <div class="py-2"><strong>Department:</strong> {{ auth.user?.department }}</div>
        </div>
      </v-col>
      <v-col cols="12" md="6">
        <div class="bv-card pa-6">
          <h2 class="font-display text-h6 font-weight-bold mb-3">Change Password</h2>
          <v-form @submit.prevent="changePw">
            <v-text-field v-model="currentPassword" label="Current Password" type="password" class="mb-2" />
            <v-text-field v-model="newPassword" label="New Password" type="password" class="mb-3" />
            <v-btn type="submit" class="bv-btn-primary">Update Password</v-btn>
          </v-form>
        </div>
      </v-col>
    </v-row>
  </div>
</template>
<script setup>
import { ref } from 'vue'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
const auth = useAuthStore(); const ui = useUiStore()
const currentPassword = ref(''); const newPassword = ref('')
async function changePw() {
  try { await api.post('/auth/change-password', { currentPassword: currentPassword.value, newPassword: newPassword.value }); ui.success('Password updated!'); currentPassword.value = ''; newPassword.value = '' } catch (e) { ui.error(e) }
}
</script>
