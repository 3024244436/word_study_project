import axios from 'axios'
import { toast } from './toast'
import { t, localizeServerMessage } from './i18n'

const TOKEN_KEY = 'vocab-token'

let onUnauthorized = () => {}
export function setUnauthorizedHandler(fn) {
  onUnauthorized = fn
}

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api'
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (res) => res,
  (error) => {
    const res = error.response
    const url = (error.config && error.config.url) || ''
    const isAuthCall = url.includes('/auth/')

    if (res && res.status === 401 && !isAuthCall) {
      onUnauthorized()
      toast.error(t('err.session'))
      return Promise.reject(error)
    }

    let msg
    if (!res) msg = t('err.network')
    else if (res.status >= 500) msg = t('err.server')
    else msg = localizeServerMessage(res.data && res.data.message) || t('err.generic', { status: res.status })
    toast.error(msg)
    return Promise.reject(error)
  }
)

export default {
  // auth (US-01)
  register(name, password) { return http.post('/auth/register', { name, password }).then(r => r.data) },
  login(name, password) { return http.post('/auth/login', { name, password }).then(r => r.data) },
  me() { return http.get('/auth/me').then(r => r.data) },

  // wordbooks (US-02)
  listWordbooks() { return http.get('/wordbooks').then(r => r.data) },
  createWordbook(book) { return http.post('/wordbooks', book).then(r => r.data) },
  updateWordbook(id, book) { return http.put(`/wordbooks/${id}`, book).then(r => r.data) },
  deleteWordbook(id) { return http.delete(`/wordbooks/${id}`) },

  // dictionary (US-04)
  lookup(term) { return http.get('/dict/lookup', { params: { term } }).then(r => r.data) },
  example(term) { return http.get('/dict/example', { params: { term } }).then(r => r.data) },

  // words (US-04)
  listWords(wordbookId) { return http.get('/words', { params: { wordbookId } }).then(r => r.data) },
  getWord(id) { return http.get(`/words/${id}`).then(r => r.data) },
  createWord(word) { return http.post('/words', word).then(r => r.data) },
  createWords(wordbookId, words) { return http.post('/words/batch', { wordbookId, words }).then(r => r.data) },
  updateWord(id, word) { return http.put(`/words/${id}`, word).then(r => r.data) },
  deleteWord(id) { return http.delete(`/words/${id}`) },
  backfillExamples(wordbookId, afterId, limit) {
    return http.post('/words/backfill-examples', null, { params: { wordbookId, afterId, limit } }).then(r => r.data)
  },

  // review / mistakes / mastery (US-05, US-06, US-07)
  due(wordbookId, limit) { return http.get('/review/due', { params: { wordbookId, limit } }).then(r => r.data) },
  quiz(params) { return http.get('/review/quiz', { params }).then(r => r.data) },
  grade(id, grade) { return http.post(`/review/${id}`, null, { params: { grade } }).then(r => r.data) },
  master(id) { return http.post(`/review/${id}/master`).then(r => r.data) },
  unmaster(id) { return http.delete(`/review/${id}/master`).then(r => r.data) },

  // settings (US-10)
  getSettings() { return http.get('/settings').then(r => r.data) },
  saveSettings(settings) { return http.put('/settings', settings).then(r => r.data) }
}
