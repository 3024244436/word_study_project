import { reactive } from 'vue'

export const localeState = reactive({ lang: 'zh' })

export function setLang(lang) {
  throw new Error('TDD Red: setLang not implemented')
}

export function t(key) {
  return key
}

export function localizeServerMessage(msg) {
  throw new Error('TDD Red: localizeServerMessage not implemented')
}
