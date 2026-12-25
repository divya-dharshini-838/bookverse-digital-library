<template>
  <div class="bv-paper-bg d-flex align-center justify-center pa-4 pa-md-8" style="min-height: 100vh;">
    <div class="bv-card overflow-hidden" style="max-width: 980px; width: 100%;">
      <v-row no-gutters>
        <v-col cols="12" md="6" class="d-none d-md-flex flex-column justify-space-between pa-8" style="background: #E8DCFF;">
          <router-link to="/" class="d-flex align-center ga-3 text-decoration-none">
            <OwlMascot :size="48" />
            <div>
              <div class="font-display text-h5 font-weight-bold" style="color: #34265C;">BookVerse</div>
              <div class="text-caption font-weight-bold" style="color: #5F5B6B;">Explore. Read. Discover.</div>
            </div>
          </router-link>

          <div class="text-center my-4">
            <ReadingUnderTree :width="300" />
            <h2 class="font-display text-h5 font-weight-bold mt-4" style="color: #34265C;">Welcome back, reader!</h2>
            <p class="text-body-2 mt-1" style="color: #4E4566;">Your bookshelf, due dates, and recommendations are waiting.</p>
          </div>

          <div class="pa-4 rounded-xl" style="background: rgba(255,255,255,0.65); border: 2px dashed rgba(52,38,92,0.2);">
            <div class="text-caption font-weight-bold mb-2" style="color: #34265C;">QUICK DEMO LOGIN</div>
            <div class="d-flex flex-wrap ga-2">
              <v-btn size="small" class="bv-btn-primary" @click="fill('student@bookverse.edu','Student@123')">Student</v-btn>
              <v-btn size="small" class="bv-btn-yellow" @click="fill('faculty@bookverse.edu','Faculty@123')">Faculty</v-btn>
              <v-btn size="small" class="bv-btn-peach" @click="fill('librarian@bookverse.edu','Librarian@123')">Librarian</v-btn>
              <v-btn size="small" class="bv-btn-outline" @click="fill('admin@bookverse.edu','Admin@123')">Admin</v-btn>
            </div>
          </div>
        </v-col>

        <v-col cols="12" md="6" class="pa-7 pa-md-10 d-flex flex-column justify-center">
          <div class="d-flex d-md-none align-center ga-3 mb-5">
            <OwlMascot :size="40" />
            <span class="font-display text-h5 font-weight-bold" style="color: #34265C;">BookVerse</span>
          </div>

          <h1 class="font-display text-h4 font-weight-bold mb-1" style="color: #34265C;">Sign In</h1>
          <p class="text-body-2 mb-6" style="color: #5F5B6B;">Enter your BookVerse email and password to step inside.</p>

          <v-alert v-if="errorMsg" type="error" variant="tonal" rounded="xl" density="compact" class="mb-4">
            {{ errorMsg }}
          </v-alert>

          <v-form ref="formRef" @submit.prevent="submit">
            <v-text-field
              v-model="email"
              label="Email address"
              type="email"
              :rules="[v => !!v || 'Please enter your email']"
              class="mb-2"
            />
            <v-text-field
              v-model="password"
              label="Password"
              :type="showPass ? 'text' : 'password'"
              :append-inner-icon="showPass ? 'mdi-eye-off' : 'mdi-eye'"
              @click:append-inner="showPass = !showPass"
              :rules="[v => !!v || 'Please enter your password']"
              class="mb-4"
            />
            <v-btn type="submit" size="large" block class="bv-btn-primary" :loading="loading">
              Open My Library
            </v-btn>
          </v-form>

          <div class="d-flex d-md-none flex-wrap ga-2 mt-4">
            <v-btn size="x-small" class="bv-btn-primary" @click="fill('student@bookverse.edu','Student@123')">Student</v-btn>
            <v-btn size="x-small" class="bv-btn-yellow" @click="fill('faculty@bookverse.edu','Faculty@123')">Faculty</v-btn>
            <v-btn size="x-small" class="bv-btn-peach" @click="fill('librarian@bookverse.edu','Librarian@123')">Librarian</v-btn>
            <v-btn size="x-small" class="bv-btn-outline" @click="fill('admin@bookverse.edu','Admin@123')">Admin</v-btn>
          </div>

          <div class="text-center mt-6 text-body-2" style="color: #5F5B6B;">
            New to BookVerse?
            <router-link to="/register" class="font-weight-bold text-decoration-none" style="color: #34265C;">
              Create a free account
            </router-link>
          </div>
          <div class="text-center mt-2">
            <router-link to="/" class="text-caption font-weight-bold text-decoration-none" style="color: #E0724C;">
              ← Back to homepage
            </router-link>
          </div>
        </v-col>
      </v-row>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import OwlMascot from '@/components/illustrations/OwlMascot.vue'
import ReadingUnderTree from '@/components/illustrations/ReadingUnderTree.vue'

const email = ref('')
const password = ref('')
const showPass = ref(false)
const loading = ref(false)
const errorMsg = ref('')
const formRef = ref(null)
const auth = useAuthStore()
const ui = useUiStore()
const router = useRouter()
const route = useRoute()

function fill(e, p) { email.value = e; password.value = p; errorMsg.value = '' }

async function submit() {
  const { valid } = await formRef.value.validate()
  if (!valid) return
  loading.value = true
  errorMsg.value = ''
  try {
    const u = await auth.login(email.value, password.value)
    ui.success(`Welcome back to BookVerse, ${u.fullName}!`)
    router.push(route.query.redirect || '/dashboard')
  } catch (err) {
    const data = err?.response?.data
    errorMsg.value = (typeof data === 'object' && data?.message) || (typeof data === 'string' && data) || 'Could not sign in. Please check your credentials.'
  } finally {
    loading.value = false
  }
}
</script>
