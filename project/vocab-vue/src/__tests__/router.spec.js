import { describe, it, expect, beforeEach } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { createAppRouter } from '../router'
import { useAuthStore } from '../stores/auth'

describe('Vue Router auth guards (TDD Red)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('redirects unauthenticated navigation on protected routes to /login', async () => {
    const router = createAppRouter()
    for (const path of ['/today', '/study', '/books', '/roots', '/me']) {
      await router.push(path)
      await router.isReady()
      expect(router.currentRoute.value.name).toBe('login')
    }
  })

  it('redirects authenticated user from /login to /today', async () => {
    const auth = useAuthStore()
    auth.token = 'valid-token'
    const router = createAppRouter()

    await router.push('/login')
    await router.isReady()

    expect(router.currentRoute.value.name).toBe('today')
  })
})
