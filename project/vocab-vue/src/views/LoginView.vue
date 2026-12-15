<template>
  <div class="login">
    <div class="brand">
      <div class="brand-logo">🧠</div>
      <h1>{{ $t('login.title') }}</h1>
      <p class="subtitle">{{ $t('login.subtitle') }}</p>
    </div>

    <div class="card login-card">
      <label>{{ $t('login.username') }}</label>
      <input v-model="name" autocomplete="username" @keyup.enter="submit" />

      <label>{{ $t('login.password') }}</label>
      <input v-model="password" type="password" :autocomplete="mode === 'register' ? 'new-password' : 'current-password'" @keyup.enter="submit" />

      <p v-if="mode === 'register'" class="pw-hint">{{ $t('login.pwHint') }}</p>

      <button class="btn-primary" :disabled="busy || !name.trim() || !password" @click="submit">
        {{ mode === 'register' ? $t('login.register') : $t('login.login') }}
      </button>

      <button class="btn-link" @click="toggleMode">
        {{ mode === 'register' ? $t('login.toLogin') : $t('login.toRegister') }}
      </button>
    </div>
  </div>
</template>

<script>
import { useAuthStore } from '../stores/auth'

export default {
  name: 'LoginView',
  setup() {
    return { auth: useAuthStore() }
  },
  data() {
    return { name: '', password: '', mode: 'login', busy: false }
  },
  methods: {
    toggleMode() { this.mode = this.mode === 'login' ? 'register' : 'login' },
    async submit() {
      const name = this.name.trim()
      if (!name || !this.password || this.busy) return
      this.busy = true
      try {
        if (this.mode === 'register') await this.auth.register(name, this.password)
        else await this.auth.login(name, this.password)
        this.$router.push({ name: 'today' })
      } catch (e) {
        // interceptor showed the error toast
      } finally {
        this.busy = false
      }
    }
  }
}
</script>

<style scoped>
.login { display: flex; flex-direction: column; justify-content: center; min-height: 100%; padding: 24px 20px; }
.brand { text-align: center; margin-bottom: 24px; }
.brand-logo { font-size: 48px; }
.brand h1 { font-size: 26px; margin-top: 8px; }
.subtitle { color: var(--muted); font-size: 14px; margin-top: 4px; }
.login-card { display: flex; flex-direction: column; gap: 6px; }
.login-card label { margin-top: 8px; }
.pw-hint { font-size: 12px; color: var(--muted); margin-top: 4px; }
.btn-primary {
  margin-top: 16px; padding: 13px; border: none;
  background: var(--primary); color: #fff; border-radius: 11px;
  font-size: 16px; font-weight: 700; cursor: pointer;
}
.btn-primary:hover:not(:disabled) { background: var(--primary-dark); }
.btn-primary:disabled { opacity: .5; cursor: not-allowed; }
.btn-link {
  margin-top: 12px; background: none; border: none; color: var(--primary);
  font-size: 14px; cursor: pointer;
}
</style>
