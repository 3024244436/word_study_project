<template>
  <div class="phone">
    <header v-if="showChrome" class="app-header">
      <h1>{{ $t('app.title') }}</h1>
      <div class="header-right">
        <button class="theme-btn" @click="cycleTheme" :title="'Theme: ' + themeName" :aria-label="'Switch theme (current: ' + themeName + ')'">{{ themeIcon }}</button>
        <span class="active-user">👤 {{ userName }}</span>
      </div>
    </header>

    <main class="app-content">
      <div v-if="loading && showChrome" class="app-loading"><span class="spinner"></span></div>
      <router-view v-else :key="$route.path" />
    </main>

    <TabBar v-if="showChrome" />

    <Toast />
    <ConfirmSheet />
  </div>
</template>

<script>
import TabBar from './components/TabBar.vue'
import Toast from './components/Toast.vue'
import ConfirmSheet from './components/ConfirmSheet.vue'
import { useAuthStore } from './stores/auth'
import { useWordbooksStore } from './stores/wordbooks'
import { themeState, themes, cycleTheme, initTheme } from './theme'

export default {
  name: 'App',
  components: { TabBar, Toast, ConfirmSheet },
  setup() {
    return {
      authStore: useAuthStore(),
      booksStore: useWordbooksStore(),
      cycleTheme
    }
  },
  data() {
    return { loading: true }
  },
  computed: {
    showChrome() {
      return this.authStore.isAuthed && this.$route.name !== 'login'
    },
    userName() {
      return this.authStore.user ? this.authStore.user.name : ''
    },
    currentTheme() {
      return themes.find(t => t.key === themeState.key) || themes[0]
    },
    themeIcon() { return this.currentTheme.icon },
    themeName() { return this.currentTheme.name }
  },
  watch: {
    'authStore.isAuthed'(now, before) {
      if (now && !before) this.loadAll()
    }
  },
  methods: {
    async loadAll() {
      this.loading = true
      try {
        await this.authStore.fetchMe()
        await this.booksStore.load()
      } catch (e) {
        // 401 -> handler logged out and redirected to /login
      } finally {
        this.loading = false
      }
    }
  },
  mounted() {
    initTheme()
    if (this.authStore.isAuthed) this.loadAll()
    else this.loading = false
  }
}
</script>
