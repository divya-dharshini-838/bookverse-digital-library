import { describe, expect, it, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'
import BookCard from '@/components/BookCard.vue'
import OwlMascot from '@/components/illustrations/OwlMascot.vue'

describe('BookVerse Frontend Tests', () => {
  beforeEach(() => { setActivePinia(createPinia()); localStorage.clear() })

  it('renders OwlMascot SVG illustration', () => {
    const w = mount(OwlMascot, { props: { size: 64 } })
    expect(w.find('svg').exists()).toBe(true)
  })

  it('renders BookCard with title, author, and availability', () => {
    const w = mount(BookCard, {
      props: {
        book: { id: 1, title: 'Steal Like an Artist', department: 'Design', publicationYear: 2012, shelfCode: 'DS-B2-04', coverColor: '#FF9874', coverAccent: '#FFF8E7', availableCopies: 2, totalCopies: 2, authors: [{ name: 'Austin Kleon' }] }
      }
    })
    expect(w.text()).toContain('Steal Like an Artist')
    expect(w.text()).toContain('Austin Kleon')
    expect(w.text()).toContain('2 available')
  })

  it('clears auth state on logout', () => {
    const auth = useAuthStore()
    auth.token = 'demo-jwt'
    auth.user = { id: 1, fullName: 'Maya Patel', role: 'STUDENT' }
    auth.logout()
    expect(auth.isAuthenticated).toBe(false)
    expect(auth.user).toBeNull()
  })
})
