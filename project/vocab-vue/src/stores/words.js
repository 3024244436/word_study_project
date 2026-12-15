import { defineStore } from 'pinia'
import api from '../api'
import { toast } from '../toast'
import { t } from '../i18n'

export const useWordsStore = defineStore('words', {
  state: () => ({
    bookId: null,
    words: []
  }),
  actions: {
    async load(bookId) {
      this.bookId = bookId
      try {
        this.words = await api.listWords(bookId)
      } catch (e) { /* handled by interceptor */ }
    },
    async add(payload) {
      try {
        await api.createWord({ ...payload, wordbookId: this.bookId })
        await this.load(this.bookId)
        toast.success(t('word.saved'))
      } catch (e) { /* handled by interceptor */ }
    },
    async update(id, patch) {
      try {
        await api.updateWord(id, patch)
        await this.load(this.bookId)
        toast.success(t('word.saved'))
      } catch (e) { /* handled by interceptor */ }
    },
    async remove(id) {
      try {
        await api.deleteWord(id)
        await this.load(this.bookId)
        toast.success(t('word.deleted'))
      } catch (e) { /* handled by interceptor */ }
    }
  }
})
