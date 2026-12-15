import { describe, it, expect, vi, beforeEach } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import api from '../api'
import { useAuthStore } from '../stores/auth'
import { useWordbooksStore } from '../stores/wordbooks'
import { useWordsStore } from '../stores/words'

describe('Pinia stores (TDD Green)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    vi.restoreAllMocks()
  })

  it('auth store login persists token/user and logout clears all stores', async () => {
    vi.spyOn(api, 'login').mockResolvedValue({ token: 'tk-1', id: 7, name: 'alice' })
    const auth = useAuthStore()
    const books = useWordbooksStore()
    const words = useWordsStore()
    books.books = [{ id: 1, due: 3 }]
    words.words = [{ id: 11, term: 'inspect' }]

    await auth.login('alice', 'pass123')

    expect(auth.isAuthed).toBe(true)
    expect(localStorage.getItem('vocab-token')).toBe('tk-1')
    expect(JSON.parse(localStorage.getItem('vocab-user'))).toEqual({ id: 7, name: 'alice' })

    auth.logout()

    expect(auth.isAuthed).toBe(false)
    expect(localStorage.getItem('vocab-token')).toBeNull()
    expect(books.books).toEqual([])
    expect(words.words).toEqual([])
  })

  it('wordbooks store computes totalDue and reloads after add and remove', async () => {
    const listSpy = vi.spyOn(api, 'listWordbooks').mockResolvedValue([
      { id: 1, name: 'CET4', due: 12 },
      { id: 2, name: 'GRE', due: 8 }
    ])
    const createSpy = vi.spyOn(api, 'createWordbook').mockResolvedValue({ id: 3, name: 'IELTS', due: 0 })
    const deleteSpy = vi.spyOn(api, 'deleteWordbook').mockResolvedValue()

    const store = useWordbooksStore()
    await store.load()

    expect(store.totalDue).toBe(20)
    expect(store.byId(2).name).toBe('GRE')

    await store.add({ name: 'IELTS', color: '#6d86ff', dailyTarget: 20 })
    expect(createSpy).toHaveBeenCalledTimes(1)
    expect(listSpy).toHaveBeenCalledTimes(2)

    await store.remove(1)
    expect(deleteSpy).toHaveBeenCalledWith(1)
    expect(listSpy).toHaveBeenCalledTimes(3)
  })

  it('words store loads by wordbookId and attaches bookId on add', async () => {
    vi.spyOn(api, 'listWords').mockResolvedValue([{ id: 5, term: 'predict' }])
    const createWordSpy = vi.spyOn(api, 'createWord').mockResolvedValue({ id: 6, term: 'dictate' })

    const store = useWordsStore()
    await store.load(9)
    expect(store.bookId).toBe(9)
    expect(store.words).toHaveLength(1)

    await store.add({ term: 'dictate', meaning: '口述' })
    expect(createWordSpy).toHaveBeenCalledWith({ term: 'dictate', meaning: '口述', wordbookId: 9 })
  })
})
