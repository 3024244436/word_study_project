import { defineStore } from 'pinia'

export const useWordsStore = defineStore('words', {
  state: () => ({
    bookId: null,
    words: []
  }),
  actions: {
    async load() {
      throw new Error('TDD Red: words.load not implemented')
    },
    async add() {
      throw new Error('TDD Red: words.add not implemented')
    },
    async update() {
      throw new Error('TDD Red: words.update not implemented')
    },
    async remove() {
      throw new Error('TDD Red: words.remove not implemented')
    }
  }
})
