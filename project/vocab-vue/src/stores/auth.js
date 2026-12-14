import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: null,
    user: null
  }),
  getters: {
    isAuthed: () => false
  },
  actions: {
    async login() {
      throw new Error('TDD Red: auth.login not implemented')
    },
    async register() {
      throw new Error('TDD Red: auth.register not implemented')
    },
    async fetchMe() {
      throw new Error('TDD Red: auth.fetchMe not implemented')
    },
    logout() {
      throw new Error('TDD Red: auth.logout not implemented')
    }
  }
})
