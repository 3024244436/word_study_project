<template>
  <div>
    <h2 class="view-title">{{ $t('nav.me') }}</h2>

    <div class="card me-card">
      <div class="me-avatar">👤</div>
      <div class="me-name">{{ auth.user ? auth.user.name : '' }}</div>
    </div>

    <div class="card row-card col">
      <div class="row-label">{{ $t('me.limits') }}</div>
      <div class="limit-row">
        <label>{{ $t('me.dailyNew') }}</label>
        <input type="number" min="0" max="500" v-model.number="settings.dailyNewLimit" />
      </div>
      <div class="limit-row">
        <label>{{ $t('me.dailyReview') }}</label>
        <input type="number" min="0" max="2000" v-model.number="settings.dailyReviewLimit" />
      </div>
      <button class="btn-save" @click="saveSettings">{{ $t('me.save') }}</button>
    </div>

    <div class="card row-card">
      <div class="row-label">{{ $t('me.language') }}</div>
      <div class="seg">
        <button :class="{ active: lang === 'zh' }" @click="setLang('zh')">中文</button>
        <button :class="{ active: lang === 'en' }" @click="setLang('en')">EN</button>
      </div>
    </div>

    <div class="card row-card">
      <div class="row-label">{{ $t('me.accent') }}</div>
      <div class="seg">
        <button :class="{ active: accent === 'us' }" @click="pickAccent('us')">🇺🇸 {{ $t('me.us') }}</button>
        <button :class="{ active: accent === 'uk' }" @click="pickAccent('uk')">🇬🇧 {{ $t('me.uk') }}</button>
      </div>
    </div>

    <div class="card row-card col">
      <div class="row-label">{{ $t('me.theme') }}</div>
      <div class="themes">
        <button
          v-for="tm in themes" :key="tm.key"
          class="theme-opt" :class="{ active: themeState.key === tm.key }"
          @click="setTheme(tm.key)"
        >{{ tm.icon }} {{ tm.name }}</button>
      </div>
    </div>

    <button class="logout" @click="logout">{{ $t('me.logout') }}</button>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../toast'
import { useAuthStore } from '../stores/auth'
import { themes, themeState, setTheme } from '../theme'
import { speakState, setAccent, speakWord } from '../speak'
import { localeState, setLang, t } from '../i18n'

export default {
  name: 'ProfileView',
  setup() {
    return { auth: useAuthStore(), themes, themeState, setTheme, setLang, localeState, speakState }
  },
  data() {
    return { settings: { dailyNewLimit: 20, dailyReviewLimit: 200 } }
  },
  computed: {
    lang() { return this.localeState.lang },
    accent() { return this.speakState.accent }
  },
  methods: {
    pickAccent(a) {
      setAccent(a)
      speakWord('example')
    },
    async saveSettings() {
      try {
        this.settings = await api.saveSettings(this.settings)
        toast.success(t('me.settingsSaved'))
      } catch (e) { /* interceptor toasts */ }
    },
    logout() {
      this.auth.logout()
      this.$router.push({ name: 'login' })
    }
  },
  async mounted() {
    try { this.settings = await api.getSettings() } catch (e) { /* ignore */ }
  }
}
</script>

<style scoped>
.me-card { display: flex; align-items: center; gap: 14px; margin-bottom: 12px; }
.me-avatar { width: 52px; height: 52px; border-radius: 50%; background: var(--input); display: flex; align-items: center; justify-content: center; font-size: 26px; }
.me-name { font-size: 18px; font-weight: 700; }

.row-card { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 12px; }
.row-card.col { flex-direction: column; align-items: stretch; }
.row-label { font-size: 14px; font-weight: 600; }
.limit-row { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-top: 8px; }
.limit-row label { font-size: 14px; color: var(--muted); margin: 0; }
.limit-row input { width: 90px; padding: 8px 10px; }
.btn-save { margin-top: 12px; padding: 10px; border: none; background: var(--primary); color: #fff; border-radius: 10px; font-size: 14px; font-weight: 700; cursor: pointer; }

.seg { display: flex; gap: 6px; }
.seg button { padding: 7px 14px; border: 1px solid var(--border); background: var(--input); color: var(--muted); border-radius: 9px; font-size: 13px; font-weight: 600; cursor: pointer; }
.seg button.active { background: var(--primary); color: #fff; border-color: var(--primary); }

.themes { display: grid; grid-template-columns: repeat(auto-fill, minmax(96px, 1fr)); gap: 8px; margin-top: 12px; }
.theme-opt { padding: 9px; border: 1px solid var(--border); background: var(--input); color: var(--text); border-radius: 10px; font-size: 13px; font-weight: 600; cursor: pointer; }
.theme-opt.active { border-color: var(--primary); background: var(--card); }

.logout { width: 100%; margin-top: 8px; padding: 13px; border: 1px solid var(--expense); background: transparent; color: var(--expense); border-radius: 11px; font-size: 15px; font-weight: 700; cursor: pointer; }
.logout:hover { background: var(--expense); color: #fff; }
</style>
