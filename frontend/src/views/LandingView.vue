<template>
  <div class="bv-paper-bg" style="min-height: 100vh;">
    <!-- Top Navbar -->
    <header class="px-6 py-4 d-flex align-center justify-space-between" style="max-width: 1280px; margin: 0 auto;">
      <router-link to="/" class="d-flex align-center ga-3 text-decoration-none">
        <OwlMascot :size="48" />
        <div>
          <div class="font-display text-h5 font-weight-bold" style="color: #34265C; line-height: 1;">BookVerse</div>
          <div class="text-caption font-weight-bold" style="color: #E0724C;">Explore. Read. Discover.</div>
        </div>
      </router-link>
      <div class="d-none d-md-flex align-center ga-6 font-weight-bold" style="color: #34265C;">
        <a href="#featured" class="text-decoration-none" style="color: inherit;">Featured</a>
        <a href="#categories" class="text-decoration-none" style="color: inherit;">Categories</a>
        <a href="#how" class="text-decoration-none" style="color: inherit;">How It Works</a>
        <a href="#voices" class="text-decoration-none" style="color: inherit;">Stories</a>
      </div>
      <div class="d-flex align-center ga-3">
        <v-btn class="bv-btn-outline" to="/login">Login</v-btn>
        <v-btn class="bv-btn-primary" to="/register">Join Free</v-btn>
      </div>
    </header>

    <!-- Hero -->
    <section class="px-6 pt-6 pb-14" style="max-width: 1280px; margin: 0 auto;">
      <v-row align="center">
        <v-col cols="12" md="6">
          <div class="bv-pill mb-5" style="background: #E8DCFF; color: #34265C;">
            <Sparkles :size="15" /> Your cozy university reading universe
          </div>
          <h1 class="font-display font-weight-bold mb-5" style="font-size: clamp(2.4rem, 4.8vw, 3.8rem); line-height: 1.08; color: #34265C;">
            A world of knowledge is waiting for you.
          </h1>
          <p class="text-h6 mb-7" style="color: #5F5B6B; font-weight: 500; line-height: 1.55; max-width: 520px;">
            Discover inspiring textbooks, timeless fiction, and curated reading paths — reserve copies in one tap and track every book you love.
          </p>
          <div class="d-flex flex-wrap ga-3 mb-8">
            <v-btn size="large" class="bv-btn-yellow px-7" to="/catalogue">
              <Compass :size="18" class="mr-2" /> Explore Books
            </v-btn>
            <v-btn size="large" class="bv-btn-primary px-7" to="/login">
              <LogIn :size="18" class="mr-2" /> Login
            </v-btn>
          </div>
          <div class="d-flex flex-wrap ga-5">
            <div>
              <div class="font-display text-h5 font-weight-bold" style="color: #34265C;">{{ landing.totalBooks || 16 }}+</div>
              <div class="text-caption font-weight-bold" style="color: #5F5B6B;">Curated Titles</div>
            </div>
            <div>
              <div class="font-display text-h5 font-weight-bold" style="color: #34265C;">{{ landing.totalCopies || 28 }}+</div>
              <div class="text-caption font-weight-bold" style="color: #5F5B6B;">Shelf Copies</div>
            </div>
            <div>
              <div class="font-display text-h5 font-weight-bold" style="color: #34265C;">{{ landing.totalCategories || 8 }}</div>
              <div class="text-caption font-weight-bold" style="color: #5F5B6B;">Reading Worlds</div>
            </div>
          </div>
        </v-col>
        <v-col cols="12" md="6">
          <div class="bv-card pa-4 pa-md-6" style="background: #FFFDF5;">
            <StudentsReadingHero />
          </div>
        </v-col>
      </v-row>
    </section>

    <!-- Featured Books -->
    <section id="featured" class="px-6 py-12" style="max-width: 1280px; margin: 0 auto;">
      <div class="d-flex flex-wrap align-end justify-space-between mb-7 ga-4">
        <div>
          <span class="bv-pill mb-2" style="background: #F9C74F; color: #252525;">Editor's Shelf</span>
          <h2 class="font-display text-h4 font-weight-bold" style="color: #34265C;">Featured Books</h2>
        </div>
        <v-btn class="bv-btn-outline" to="/catalogue">Browse All Books</v-btn>
      </div>
      <v-row>
        <v-col v-for="book in landing.featuredBooks.slice(0, 4)" :key="book.id" cols="12" sm="6" md="3">
          <BookCard :book="book" @select="goCatalogue" />
        </v-col>
      </v-row>
    </section>

    <!-- Popular Categories -->
    <section id="categories" class="px-6 py-12" style="max-width: 1280px; margin: 0 auto;">
      <div class="text-center mb-8">
        <span class="bv-pill mb-2" style="background: #CDEBFF; color: #214B70;">Pick Your Mood</span>
        <h2 class="font-display text-h4 font-weight-bold" style="color: #34265C;">Popular Categories</h2>
      </div>
      <v-row>
        <v-col v-for="cat in landing.categories" :key="cat.id" cols="12" sm="6" md="3">
          <div class="bv-card bv-card-hover pa-5 h-100 cursor-pointer" :style="{ background: cat.accentColor }" @click="goCatalogue">
            <div class="font-display text-h6 font-weight-bold mb-1" style="color: #252525;">{{ cat.name }}</div>
            <div class="text-body-2" style="color: #3B3745;">{{ cat.description }}</div>
          </div>
        </v-col>
      </v-row>
    </section>

    <!-- How It Works -->
    <section id="how" class="px-6 py-12" style="max-width: 1280px; margin: 0 auto;">
      <div class="text-center mb-8">
        <span class="bv-pill mb-2" style="background: #CDEFD5; color: #1E5A35;">Easy as 1-2-3</span>
        <h2 class="font-display text-h4 font-weight-bold" style="color: #34265C;">How BookVerse Works</h2>
      </div>
      <v-row>
        <v-col cols="12" md="4">
          <div class="bv-card pa-6 text-center h-100">
            <BookStackStars :width="150" class="mb-3" />
            <h3 class="font-display text-h6 font-weight-bold mb-2" style="color: #34265C;">1. Discover &amp; Filter</h3>
            <p class="text-body-2 mb-0" style="color: #5F5B6B;">Search by title, author, ISBN, or department and see live shelf availability instantly.</p>
          </div>
        </v-col>
        <v-col cols="12" md="4">
          <div class="bv-card pa-6 text-center h-100">
            <StudentCelebrating :width="160" class="mb-3" />
            <h3 class="font-display text-h6 font-weight-bold mb-2" style="color: #34265C;">2. Borrow or Reserve</h3>
            <p class="text-body-2 mb-0" style="color: #5F5B6B;">Grab available copies at the counter or join the waitlist queue with automatic hold alerts.</p>
          </div>
        </v-col>
        <v-col cols="12" md="4">
          <div class="bv-card pa-6 text-center h-100">
            <ReadingUnderTree :width="190" class="mb-3" />
            <h3 class="font-display text-h6 font-weight-bold mb-2" style="color: #34265C;">3. Read &amp; Track</h3>
            <p class="text-body-2 mb-0" style="color: #5F5B6B;">Keep track of due dates, renew online, and build your personal university reading habit.</p>
          </div>
        </v-col>
      </v-row>
    </section>

    <!-- Testimonials -->
    <section id="voices" class="px-6 py-12" style="max-width: 1280px; margin: 0 auto;">
      <div class="text-center mb-8">
        <span class="bv-pill mb-2" style="background: #FF9874; color: #252525;">Campus Love</span>
        <h2 class="font-display text-h4 font-weight-bold" style="color: #34265C;">What Readers Say</h2>
      </div>
      <v-row>
        <v-col v-for="t in testimonials" :key="t.name" cols="12" md="4">
          <div class="bv-card pa-6 h-100 d-flex flex-column" :style="{ background: t.bg }">
            <p class="text-body-1 font-weight-bold mb-5" style="color: #252525; line-height: 1.55;">“{{ t.quote }}”</p>
            <div class="mt-auto">
              <div class="font-display font-weight-bold" style="color: #34265C;">{{ t.name }}</div>
              <div class="text-caption font-weight-bold" style="color: #5F5B6B;">{{ t.role }}</div>
            </div>
          </div>
        </v-col>
      </v-row>
    </section>

    <!-- Footer -->
    <footer class="mt-10 py-10 px-6" style="background: #34265C; color: #FFF8E7;">
      <div class="d-flex flex-wrap align-center justify-space-between ga-6" style="max-width: 1280px; margin: 0 auto;">
        <div class="d-flex align-center ga-3">
          <OwlMascot :size="48" />
          <div>
            <div class="font-display text-h5 font-weight-bold">BookVerse</div>
            <div class="text-caption" style="color: #F9C74F;">Explore. Read. Discover.</div>
          </div>
        </div>
        <div class="d-flex flex-wrap ga-5 text-body-2 font-weight-bold">
          <router-link to="/catalogue" class="text-decoration-none text-white">Catalogue</router-link>
          <router-link to="/login" class="text-decoration-none text-white">Sign In</router-link>
          <router-link to="/register" class="text-decoration-none text-white">Register</router-link>
        </div>
        <div class="text-caption" style="color: #E8DCFF;">© 2026 BookVerse Digital Library · Handcrafted with curiosity.</div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Sparkles, Compass, LogIn } from 'lucide-vue-next'
import api from '@/api/client'
import OwlMascot from '@/components/illustrations/OwlMascot.vue'
import StudentsReadingHero from '@/components/illustrations/StudentsReadingHero.vue'
import BookStackStars from '@/components/illustrations/BookStackStars.vue'
import StudentCelebrating from '@/components/illustrations/StudentCelebrating.vue'
import ReadingUnderTree from '@/components/illustrations/ReadingUnderTree.vue'
import BookCard from '@/components/BookCard.vue'

const router = useRouter()
const landing = ref({ totalBooks: 0, totalCopies: 0, totalCategories: 0, totalMembers: 0, featuredBooks: [], categories: [] })

const testimonials = [
  { name: 'Maya Patel', role: 'B.Tech Computer Science', bg: '#FFFFFF', quote: 'BookVerse actually makes checking due dates fun. I reserved Project Hail Mary in two seconds!' },
  { name: 'Dr. Elena Brooks', role: 'Faculty, CS Department', bg: '#FFFDF5', quote: 'Filtering books by department saves me so much prep time before every semester lecture.' },
  { name: 'Noah Kim', role: 'Interaction Design', bg: '#FFFFFF', quote: 'The warmest, friendliest library interface I have ever used — it feels like a real campus café.' }
]

function goCatalogue() { router.push('/catalogue') }

onMounted(async () => {
  try {
    const { data } = await api.get('/public/landing')
    landing.value = data
  } catch { /* graceful fallback if API offline */ }
})
</script>
