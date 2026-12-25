import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

export const routes = [
  { path: '/', name: 'landing', component: () => import('@/views/LandingView.vue') },
  { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue'), meta: { guest: true } },
  { path: '/register', name: 'register', component: () => import('@/views/RegisterView.vue'), meta: { guest: true } },
  {
    path: '/',
    component: () => import('@/layouts/AppLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/DashboardView.vue'), meta: { title: 'My Dashboard' } },
      { path: 'catalogue', name: 'catalogue', component: () => import('@/views/CatalogueView.vue'), meta: { title: 'Explore Catalogue' } },
      { path: 'catalogue/:id', name: 'book-detail', component: () => import('@/views/BookDetailView.vue'), meta: { title: 'Book Details' } },
      { path: 'reservations', name: 'reservations', component: () => import('@/views/ReservationsView.vue'), meta: { title: 'Reservations' } },
      { path: 'fines', name: 'fines', component: () => import('@/views/FinesView.vue'), meta: { title: 'Fines & Receipts' } },
      { path: 'circulation', name: 'circulation', component: () => import('@/views/CirculationView.vue'), meta: { title: 'Issue & Return Desk', roles: ['ADMIN', 'LIBRARIAN'] } },
      { path: 'manage/books', name: 'manage-books', component: () => import('@/views/ManageBooksView.vue'), meta: { title: 'Manage Books', roles: ['ADMIN', 'LIBRARIAN'] } },
      { path: 'manage/taxonomy', name: 'manage-taxonomy', component: () => import('@/views/TaxonomyView.vue'), meta: { title: 'Authors & Categories', roles: ['ADMIN', 'LIBRARIAN'] } },
      { path: 'manage/members', name: 'manage-members', component: () => import('@/views/MembersView.vue'), meta: { title: 'Manage Members', roles: ['ADMIN', 'LIBRARIAN'] } },
      { path: 'reports', name: 'reports', component: () => import('@/views/ReportsView.vue'), meta: { title: 'Library Reports', roles: ['ADMIN', 'LIBRARIAN'] } },
      { path: 'settings', name: 'settings', component: () => import('@/views/SettingsView.vue'), meta: { title: 'Policies & Settings', roles: ['ADMIN'] } },
      { path: 'profile', name: 'profile', component: () => import('@/views/ProfileView.vue'), meta: { title: 'My Profile' } }
    ]
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/views/NotFoundView.vue') }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) return { name: 'login', query: { redirect: to.fullPath } }
  if (to.meta.guest && auth.isAuthenticated) return { name: 'dashboard' }
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) return { name: 'dashboard' }
  return true
})

export default router
