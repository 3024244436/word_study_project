<template>
  <div class="today">
    <div class="hello">
      <div class="hi">{{ $t('today.hi') }}</div>
      <div class="name">{{ auth.user ? auth.user.name : '' }}</div>
    </div>

    <div class="hero card">
      <div class="summary-grid">
        <div class="summary-item">
          <b>{{ totalWords }}</b>
          <span>{{ $t('me.total') }}</span>
        </div>
        <div class="summary-item">
          <b>{{ totalLearned }}</b>
          <span>{{ $t('me.learned') }}</span>
        </div>
        <div class="summary-item">
          <b>{{ totalMastered }}</b>
          <span>{{ $t('me.mastered') }}</span>
        </div>
        <div class="summary-item">
          <b class="accent">{{ totalDue }}</b>
          <span>{{ $t('me.due') }}</span>
        </div>
      </div>
    </div>

    <button class="start" :class="{ dim: totalDue === 0 }" @click="go">
      <span class="start-big">{{ totalDue > 0 ? $t('today.todo', { n: totalDue }) : $t('today.allDone') }}</span>
      <span class="start-sub">{{ totalDue > 0 ? $t('today.start') : $t('today.addMore') }}</span>
    </button>

    <button class="goal" @click="openGoal">
      <span>🎯 {{ $t('today.goal') }}</span>
      <span class="goal-val"><b>{{ settings.dailyNewLimit }}</b> {{ $t('today.goalUnit') }} ✎</span>
    </button>

    <div class="quick">
      <button class="q" @click="$router.push('/books')">📚 {{ $t('nav.books') }}</button>
      <button class="q" @click="$router.push({ name: 'study', query: { book: 'wrong' } })">❌ {{ $t('study.mistakes') }}</button>
    </div>

    <BottomSheet :visible="showGoal" :title="$t('today.goalTitle')" @close="showGoal = false">
      <div class="goal-sheet">
        <div class="goal-big">{{ goalDraft }} <span>{{ $t('today.goalUnit') }}</span></div>
        <WheelPicker v-model="goalDraft" :min="5" :max="100" :step="5" />
        <button class="sheet-save" @click="saveGoal">{{ $t('common.save') }}</button>
      </div>
    </BottomSheet>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../toast'
import { t } from '../i18n'
import BottomSheet from '../components/BottomSheet.vue'
import WheelPicker from '../components/WheelPicker.vue'
import { useAuthStore } from '../stores/auth'
import { useWordbooksStore } from '../stores/wordbooks'

export default {
  name: 'TodayView',
  components: { BottomSheet, WheelPicker },
  setup() {
    return { auth: useAuthStore(), books: useWordbooksStore() }
  },
  data() {
    return {
      settings: { dailyNewLimit: 20, dailyReviewLimit: 200 },
      showGoal: false,
      goalDraft: 20
    }
  },
  computed: {
    totalWords() { return this.books.books.reduce((n, b) => n + (b.total || 0), 0) },
    totalLearned() { return this.books.books.reduce((n, b) => n + (b.learned || 0), 0) },
    totalMastered() { return this.books.books.reduce((n, b) => n + (b.mastered || 0), 0) },
    totalDue() { return this.books.totalDue }
  },
  methods: {
    go() {
      this.$router.push(this.totalDue > 0 ? '/study' : '/books')
    },
    openGoal() {
      const cur = this.settings.dailyNewLimit || 20
      this.goalDraft = Math.max(5, Math.min(100, Math.round(cur / 5) * 5))
      this.showGoal = true
    },
    async saveGoal() {
      try {
        this.settings = await api.saveSettings({
          dailyNewLimit: this.goalDraft,
          dailyReviewLimit: this.settings.dailyReviewLimit || 200
        })
        this.showGoal = false
        toast.success(t('me.settingsSaved'))
      } catch (e) { /* interceptor toasts */ }
    }
  },
  async mounted() {
    await this.books.load()
    try {
      this.settings = await api.getSettings()
    } catch (e) { /* interceptor toasts */ }
  }
}
</script>

<style scoped>
.today { display: flex; flex-direction: column; gap: 14px; }
.hello { margin: 6px 0 2px; }
.hi { font-size: 14px; color: var(--muted); }
.name { font-size: 26px; font-weight: 800; letter-spacing: -0.02em; }

.hero { padding: 16px 14px; }
.summary-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; text-align: center; }
.summary-item b { display: block; font-size: 22px; font-weight: 800; font-variant-numeric: tabular-nums; }
.summary-item b.accent { color: var(--primary); }
.summary-item span { font-size: 12px; color: var(--muted); }

.start {
  border: none; cursor: pointer; text-align: left;
  background: var(--primary); color: #fff; border-radius: 18px; padding: 22px 20px;
  display: flex; flex-direction: column; gap: 4px; box-shadow: var(--shadow);
  transition: transform .12s;
}
.start:active { transform: scale(.98); }
.start.dim { background: var(--card); color: var(--text); border: 1px solid var(--border); box-shadow: none; }
.start-big { font-size: 22px; font-weight: 800; }
.start-sub { font-size: 13px; opacity: .85; }

.goal {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 16px; border: 1px solid var(--border); background: var(--card);
  border-radius: 14px; font-size: 14px; font-weight: 600; color: var(--text); cursor: pointer;
}
.goal:hover { border-color: var(--primary); }
.goal-val { color: var(--muted); font-weight: 600; }
.goal-val b { color: var(--primary); font-size: 16px; margin-right: 2px; }
.goal-sheet { display: flex; flex-direction: column; align-items: center; gap: 8px; }
.goal-big { font-size: 26px; font-weight: 800; }
.goal-big span { font-size: 14px; color: var(--muted); font-weight: 600; }
.goal-sheet .sheet-save { align-self: stretch; margin-top: 8px; padding: 13px; border: none; background: var(--primary); color: #fff; border-radius: 11px; font-size: 16px; font-weight: 700; cursor: pointer; }

.quick { display: flex; gap: 10px; }
.q {
  flex: 1; padding: 12px; border: 1px solid var(--border); background: var(--input); color: var(--text);
  border-radius: 12px; font-size: 14px; font-weight: 600; cursor: pointer;
}
.q:hover { border-color: var(--primary); }
</style>
