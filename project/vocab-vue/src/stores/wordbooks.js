import { defineStore } from 'pinia'
import api from '../api'
import { toast } from '../toast'
import { t } from '../i18n'

export const useWordbooksStore = defineStore('wordbooks', {
  state: () => ({
    books: []
  }),
  getters: {
    totalDue: (state) => state.books.reduce((sum, b) => sum + (b.due || 0), 0),
    byId: (state) => (id) => state.books.find(b => b.id === id) || null
  },
  actions: {
    async load() {
      try {
        this.books = await api.listWordbooks()
      } catch (e) { /* handled by interceptor */ }
    },
    async add({ name, color, dailyTarget }) {
      try {
        await api.createWordbook({ name, color, dailyTarget })
        await this.load()
      } catch (e) { /* handled by interceptor */ }
    },
    async update(id, patch) {
      try {
        await api.updateWordbook(id, patch)
        await this.load()
      } catch (e) { /* handled by interceptor */ }
    },
    async remove(id) {
      try {
        await api.deleteWordbook(id)
        await this.load()
        toast.success(t('book.deleted'))
      } catch (e) { /* handled by interceptor */ }
    }
  }
})
