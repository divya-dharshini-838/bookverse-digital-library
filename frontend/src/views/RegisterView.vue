<template>
  <div class="bv-paper-bg d-flex align-center justify-center pa-4 pa-md-8" style="min-height: 100vh;">
    <div class="bv-card pa-7 pa-md-9" style="max-width: 560px; width: 100%;">
      <div class="d-flex align-center justify-space-between mb-5">
        <div class="d-flex align-center ga-3">
          <OwlMascot :size="44" />
          <div>
            <h1 class="font-display text-h5 font-weight-bold" style="color: #34265C;">Join BookVerse</h1>
            <div class="text-caption" style="color: #5F5B6B;">Create your Student or Faculty library pass.</div>
          </div>
        </div>
        <BookStackStars :width="68" class="d-none d-sm-block" />
      </div>

      <v-alert v-if="errorMsg" type="error" variant="tonal" rounded="xl" density="compact" class="mb-4">{{ errorMsg }}</v-alert>

      <v-form ref="formRef" @submit.prevent="submit">
        <v-row dense>
          <v-col cols="12" sm="6">
            <v-text-field v-model="form.memberCode" label="Student / Faculty Code" placeholder="BV-STU-205" :rules="[v => !!v || 'Required']" />
          </v-col>
          <v-col cols="12" sm="6">
            <v-select v-model="form.role" label="I am a..." :items="['STUDENT', 'FACULTY']" />
          </v-col>
          <v-col cols="12">
            <v-text-field v-model="form.fullName" label="Full Name" :rules="[v => !!v || 'Required']" />
          </v-col>
          <v-col cols="12">
            <v-text-field v-model="form.email" label="Email" type="email" :rules="[v => !!v || 'Required']" />
          </v-col>
          <v-col cols="12">
            <v-text-field v-model="form.department" label="Department" placeholder="Computer Science" :rules="[v => !!v || 'Required']" />
          </v-col>
          <v-col cols="12">
            <v-text-field v-model="form.password" label="Password (6+ chars)" type="password" :rules="[v => (v && v.length >= 6) || 'Minimum 6 characters']" />
          </v-col>
        </v-row>
        <v-btn type="submit" size="large" block class="bv-btn-yellow mt-3" :loading="loading">Create My Account</v-btn>
      </v-form>

      <div class="text-center mt-5 text-body-2" style="color: #5F5B6B;">
        Already have a pass? <router-link to="/login" class="font-weight-bold text-decoration-none" style="color: #34265C;">Sign In</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import OwlMascot from '@/components/illustrations/OwlMascot.vue'
import BookStackStars from '@/components/illustrations/BookStackStars.vue'

const auth = useAuthStore()
const ui = useUiStore()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const errorMsg = ref('')
const form = reactive({ memberCode: '', fullName: '', email: '', department: '', role: 'STUDENT', password: '' })

async function submit() {
  const { valid } = await formRef.value.validate()
  if (!valid) return
  loading.value = true
  errorMsg.value = ''
  try {
    await auth.register(form)
    ui.success('Account created! Sign in to start exploring.')
    router.push('/login')
  } catch (err) {
    errorMsg.value = err?.response?.data?.message || 'Registration failed.'
  } finally {
    loading.value = false
  }
}
</script>
