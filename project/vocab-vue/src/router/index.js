import { createRouter, createWebHistory, createMemoryHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

export const routes = [
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { public: true } },
  { path: '/today', name: 'today', component: () => import('../views/TodayView.vue') },
  { path: '/study', name: 'study', component: () => import('../views/StudyView.vue') },
  { path: '/books', name: 'books', component: () => import('../views/WordbooksView.vue') },
  { path: '/books/:id', name: 'words', component: () => import('../views/WordsView.vue') },
  { path: '/word/:id', name: 'word', component: () => import('../views/WordDetailView.vue') },
  { path: '/me', name: 'me', component: () => import('../views/ProfileView.vue') },
  { path: '/:pathMatch(.*)*', redirect: '/today' }
]

export function createAppRouter(history) {
  const resolvedHistory = history || (import.meta.env.MODE === 'test' ? createMemoryHistory() : createWebHistory())
  const router = createRouter({ history: resolvedHistory, routes })
  router.beforeEach((to) => {
    const auth = useAuthStore()
    if (to.meta.public) {
      if (auth.isAuthed && to.name === 'login') return { name: 'today' }
      return true
    }
    if (!auth.isAuthed) return { name: 'login' }
    return true
  })
  return router
}

export default createAppRouter()
