import { defineStore } from 'pinia'

export const useWordbooksStore = defineStore('wordbooks', {
  state: () => ({
    books: []
  }),
  getters: {
    totalDue: () => -1,
    byId: () => () => null
  },
  actions: {
    async load() {
      throw new Error('TDD Red: wordbooks.load not implemented')
    },
    async add() {
      throw new Error('TDD Red: wordbooks.add not implemented')
    },
    async update() {
      throw new Error('TDD Red: wordbooks.update not implemented')
    },
    async remove() {
      throw new Error('TDD Red: wordbooks.remove not implemented')
    }
  }
})
