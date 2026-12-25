<template>
  <div class="d-flex bv-paper-bg" :class="{ 'bv-dark': ui.darkMode }" style="min-height: 100vh;">
    <v-navigation-drawer
      v-model="drawer"
      :temporary="mobile"
      width="268"
      :color="ui.darkMode ? '#241B3B' : '#34265C'"
      theme="dark"
      border="0"
    >
      <div class="pa-4 d-flex align-center ga-3" style="border-bottom: 1px solid rgba(255,248,231,0.12);">
        <router-link to="/dashboard" class="d-flex align-center ga-3 text-decoration-none">
          <OwlMascot :size="44" />
          <div>
            <div class="font-display text-h6 font-weight-bold text-white" style="line-height: 1.05;">BookVerse</div>
            <div class="text-caption" style="color: #F9C74F; font-weight: 700;">Explore. Read. Discover.</div>
          </div>
        </router-link>
      </div>

      <v-list nav density="comfortable" class="px-3 py-4">
        <v-list-item
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          :exact="item.exact"
          rounded="xl"
          active-class="bv-nav-active"
          class="mb-1"
        >
          <template #prepend>
            <component :is="item.icon" :size="18" class="mr-3" />
          </template>
          <v-list-item-title class="font-weight-bold text-body-2">{{ item.label }}</v-list-item-title>
        </v-list-item>
      </v-list>

      <template #append>
        <div class="pa-4" style="border-top: 1px solid rgba(255,248,231,0.12);">
          <div class="d-flex align-center ga-3 pa-2 rounded-xl" style="background: rgba(255,248,231,0.08);">
            <v-avatar :color="auth.user?.avatarColor || '#F9C74F'" size="38">
              <span class="font-display font-weight-bold text-white">{{ initials }}</span>
            </v-avatar>
            <div class="overflow-hidden">
              <div class="text-body-2 font-weight-bold text-white text-truncate">{{ auth.user?.fullName }}</div>
              <div class="text-caption" style="color: #F9C74F;">{{ auth.role }} · {{ auth.user?.memberCode }}</div>
            </div>
          </div>
        </div>
      </template>
    </v-navigation-drawer>

    <v-app-bar flat :color="ui.darkMode ? '#241B3B' : '#FFF8E7'" style="border-bottom: 2px solid var(--bv-border);">
      <v-app-bar-nav-icon @click="drawer = !drawer">
        <Menu :size="20" />
      </v-app-bar-nav-icon>
      <div class="font-display text-h6 font-weight-bold ml-1 text-truncate" style="min-width: 0;">{{ pageTitle }}</div>
      <v-spacer />
      <v-btn icon variant="text" @click="ui.toggleTheme(vuetifyTheme)" title="Toggle Light / Dark Theme" class="mr-1">
        <Sun v-if="ui.darkMode" :size="19" />
        <Moon v-else :size="19" />
      </v-btn>
      <v-btn variant="text" class="mr-2 font-weight-bold" to="/profile">
        <User :size="18" class="mr-1" /> <span class="d-none d-sm-inline">Profile</span>
      </v-btn>
      <v-btn class="bv-btn-peach mr-3" size="small" @click="logout">
        <LogOut :size="16" class="mr-1" /> Logout
      </v-btn>
    </v-app-bar>

    <v-main class="bv-paper-bg">
      <v-container fluid class="pa-4 pa-md-7" style="max-width: 1400px;">
        <router-view v-slot="{ Component }">
          <transition name="bv-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </v-container>
    </v-main>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useDisplay, useTheme } from 'vuetify'
import { useRoute, useRouter } from 'vue-router'
import {
  LayoutDashboard, BookOpen, Repeat2, BookmarkCheck, ReceiptIndianRupee,
  BookPlus, Tags, Users, BarChart3, Settings, User, LogOut, Menu, Sun, Moon
} from 'lucide-vue-next'
import OwlMascot from '@/components/illustrations/OwlMascot.vue'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'

const { mobile } = useDisplay()
const vuetifyTheme = useTheme()
const drawer = ref(!mobile.value)
watch(mobile, (isMobile) => { drawer.value = !isMobile })
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()

const navItems = computed(() => {
  const items = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard, exact: true },
    { to: '/catalogue', label: 'Book Catalogue', icon: BookOpen },
    { to: '/reservations', label: 'Reservations', icon: BookmarkCheck },
    { to: '/fines', label: 'Fines & Receipts', icon: ReceiptIndianRupee }
  ]
  if (auth.isStaff) {
    items.push(
      { to: '/circulation', label: 'Issue & Return', icon: Repeat2 },
      { to: '/manage/books', label: 'Manage Books', icon: BookPlus },
      { to: '/manage/taxonomy', label: 'Authors & Categories', icon: Tags },
      { to: '/manage/members', label: 'Manage Members', icon: Users },
      { to: '/reports', label: 'Reports & Charts', icon: BarChart3 }
    )
  }
  if (auth.isAdmin) {
    items.push({ to: '/settings', label: 'Settings & Policies', icon: Settings })
  }
  return items
})

const pageTitle = computed(() => route.meta?.title || 'BookVerse Library')
const initials = computed(() => (auth.user?.fullName || 'BV').split(' ').slice(0, 2).map((w) => w[0]).join('').toUpperCase())

function logout() {
  auth.logout()
  router.push('/')
}
</script>

<style scoped>
.bv-nav-active {
  background: #f9c74f !important;
  color: #252525 !important;
  box-shadow: 0 3px 0 #d9a426;
}
</style>
