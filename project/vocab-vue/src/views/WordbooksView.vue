<template>
  <div>
    <div class="view-head">
      <h2 class="view-title">{{ $t('book.title') }}</h2>
      <button class="add-btn" @click="openAdd" :aria-label="$t('book.new')">＋</button>
    </div>

    <div v-if="store.books.length === 0" class="empty">{{ $t('book.none') }}</div>

    <div class="book-list">
      <div v-for="b in store.books" :key="b.id" class="card book-card" @click="openWords(b)">
        <span class="book-accent" :style="{ background: b.color }"></span>
        <div class="book-body">
          <div class="book-name">{{ b.name }}</div>
          <div class="book-meta">
            {{ $t('book.words', { n: b.total }) }}
            <span v-if="b.due > 0" class="due-pill">{{ $t('book.due', { n: b.due }) }}</span>
            <span v-else class="caught-up">{{ $t('book.allCaughtUp') }}</span>
          </div>
          <div v-if="b.dailyTarget > 0" class="plan-line">📅 {{ $t('plan.card', { n: b.dailyTarget, days: daysFor(b) }) }}</div>
        </div>
        <div class="book-actions" @click.stop>
          <button class="mini danger" @click="confirmDelete(b)" :aria-label="'Delete ' + b.name">🗑</button>
          <button class="mini" @click="openPlan(b)" :aria-label="'Plan ' + b.name">📅</button>
          <button class="mini" @click="openEdit(b)" :aria-label="'Edit ' + b.name">✎</button>
          <button v-if="b.due > 0" class="study-btn" @click="study(b)">{{ $t('book.study') }} · {{ b.due }}</button>
        </div>
      </div>
    </div>

    <BottomSheet :visible="showSheet" :title="editingId ? $t('book.editName') : $t('book.new')" @close="showSheet = false">
      <div class="field">
        <label>{{ $t('book.newName') }}</label>
        <input ref="nameInput" v-model="form.name" maxlength="64" @keyup.enter="submit" />
      </div>
      <div class="field">
        <label>{{ $t('book.color') }}</label>
        <div class="swatches">
          <button
            v-for="c in colors" :key="c" class="swatch" :class="{ active: form.color === c }"
            :style="{ background: c }" :aria-label="'color ' + c" @click="form.color = c"
          ></button>
        </div>
      </div>

      <template v-if="!editingId">
        <label class="plan-label">{{ $t('plan.title') }}</label>
        <div class="plan-wheels">
          <div class="pw">
            <span class="pw-cap">{{ $t('plan.perDay') }}</span>
            <WheelPicker v-model="planPerDay" :min="1" :max="100" />
          </div>
          <div class="pw">
            <span class="pw-cap">{{ $t('plan.total') }}</span>
            <WheelPicker v-model="planTotal" :min="10" :max="2000" :step="10" />
          </div>
        </div>
        <div class="plan-estimate">{{ $t('plan.estimate', { days: planDays, date: planFinish }) }}</div>
      </template>

      <button class="sheet-save" :disabled="!form.name.trim()" @click="submit">
        {{ editingId ? $t('book.saveBtn') : $t('book.addBtn') }}
      </button>
    </BottomSheet>

    <BottomSheet :visible="showPlan" :title="$t('plan.title')" @close="showPlan = false">
      <div v-if="planBook" class="plan-sheet">
        <div class="plan-book">{{ planBook.name }}</div>
        <div class="plan-remain">{{ $t('plan.remain', { n: planTotal, total: planBook.total }) }}</div>

        <div class="plan-wheels">
          <div class="pw">
            <span class="pw-cap">{{ $t('plan.perDay') }}</span>
            <WheelPicker v-model="planPerDay" :min="1" :max="100" />
          </div>
          <div class="pw">
            <span class="pw-cap">{{ $t('plan.days') }}</span>
            <WheelPicker :model-value="planDays" @update:model-value="onDaysPick" :min="1" :max="daysMax" />
          </div>
        </div>
        <div class="plan-estimate">{{ $t('plan.estimate', { days: planDays, date: planFinish }) }}</div>

        <button class="sheet-save" @click="savePlan">{{ $t('plan.save') }}</button>
        <button v-if="planBook.dailyTarget > 0" class="plan-clear" @click="clearPlan">{{ $t('plan.clear') }}</button>
      </div>
    </BottomSheet>
  </div>
</template>

<script>
import BottomSheet from '../components/BottomSheet.vue'
import WheelPicker from '../components/WheelPicker.vue'
import { toast } from '../toast'
import { useWordbooksStore } from '../stores/wordbooks'
import { confirmDialog } from '../confirm'
import { t, localeDate } from '../i18n'

const COLORS = ['#6d86ff', '#3dd6a3', '#ff6b7a', '#ffb84d', '#a07bff', '#4dd2ff', '#ff8fcf', '#5fd06f']

export default {
  name: 'WordbooksView',
  components: { BottomSheet, WheelPicker },
  setup() {
    return { store: useWordbooksStore() }
  },
  data() {
    return {
      colors: COLORS, showSheet: false, editingId: null, form: { name: '', color: COLORS[0] },
      showPlan: false, planBook: null, planPerDay: 10, planTotal: 100
    }
  },
  computed: {
    planDays() {
      if (!this.planPerDay) return 0
      return Math.max(1, Math.ceil(this.planTotal / this.planPerDay))
    },
    daysMax() {
      return Math.max(1, Math.min(this.planTotal, 365))
    },
    planFinish() {
      const d = new Date()
      d.setDate(d.getDate() + Math.max(0, this.planDays - 1))
      return localeDate(d, { year: 'numeric', month: 'long', day: 'numeric' })
    }
  },
  methods: {
    openAdd() {
      this.editingId = null
      this.form = { name: '', color: COLORS[0] }
      this.planPerDay = 10
      this.planTotal = 100
      this.showSheet = true
      this.focusName()
    },
    openEdit(b) {
      this.editingId = b.id
      this.form = { name: b.name, color: b.color || COLORS[0] }
      this.showSheet = true
      this.focusName()
    },
    focusName() {
      this.$nextTick(() => { if (this.$refs.nameInput) this.$refs.nameInput.focus() })
    },
    async submit() {
      const name = this.form.name.trim()
      if (!name) return
      if (this.editingId) await this.store.update(this.editingId, { name, color: this.form.color })
      else await this.store.add({ name, color: this.form.color, dailyTarget: this.planPerDay })
      this.showSheet = false
    },
    openWords(b) {
      this.$router.push({ name: 'words', params: { id: b.id } })
    },
    study(b) {
      this.$router.push({ name: 'study', query: { book: b.id } })
    },
    daysFor(b) {
      const remaining = Math.max(0, b.total - b.learned)
      return b.dailyTarget > 0 ? Math.ceil(remaining / b.dailyTarget) : 0
    },
    onDaysPick(d) {
      if (!d) return
      this.planPerDay = Math.max(1, Math.min(Math.ceil(this.planTotal / d), 100))
    },
    openPlan(b) {
      this.planBook = b
      this.planPerDay = b.dailyTarget > 0 ? b.dailyTarget : 10
      const rounded = b.total > 0 ? Math.round(b.total / 10) * 10 : 100
      this.planTotal = Math.max(10, Math.min(rounded, 2000))
      this.showPlan = true
    },
    async savePlan() {
      await this.store.update(this.planBook.id, { dailyTarget: this.planPerDay })
      this.showPlan = false
      toast.success(t('plan.saved'))
    },
    async clearPlan() {
      await this.store.update(this.planBook.id, { dailyTarget: 0 })
      this.showPlan = false
    },
    async confirmDelete(b) {
      const ok = await confirmDialog(t('book.confirmDelete', { name: b.name }), { danger: true, confirmText: t('common.delete') })
      if (ok) this.store.remove(b.id)
    }
  },
  mounted() {
    this.store.load()
  }
}
</script>

<style scoped>
.view-head { display: flex; align-items: center; gap: 10px; margin: 4px 0 14px; }
.view-head .view-title { margin: 0; flex: 1; }
.add-btn {
  width: 34px; height: 34px; flex-shrink: 0; border-radius: 50%;
  background: var(--primary); color: #fff; border: none;
  font-size: 22px; line-height: 1; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
}
.add-btn:hover { background: var(--primary-dark); }

.plan-line { font-size: 12px; color: var(--primary); margin-top: 5px; font-weight: 600; }
.plan-sheet { display: flex; flex-direction: column; }
.plan-book { font-size: 18px; font-weight: 700; }
.plan-remain { font-size: 13px; color: var(--muted); margin-top: 4px; }
.plan-label { display: block; font-size: 13px; color: var(--muted); margin: 16px 0 6px; font-weight: 600; }
.plan-wheels { display: flex; gap: 12px; }
.pw { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.pw-cap { text-align: center; font-size: 12px; color: var(--muted); margin-bottom: 2px; }
.plan-estimate {
  text-align: center; font-size: 15px; font-weight: 600; margin: 8px 0 16px;
  background: var(--input); border: 1px solid var(--border); border-radius: 12px; padding: 14px 12px; line-height: 1.5;
}
.plan-clear { margin-top: 10px; background: none; border: none; color: var(--muted); font-size: 13px; cursor: pointer; }
.plan-clear:hover { color: var(--expense); }

.book-list { display: flex; flex-direction: column; gap: 10px; }
.book-card { display: flex; align-items: center; gap: 12px; cursor: pointer; padding: 14px; }
.book-accent { width: 6px; align-self: stretch; border-radius: 999px; flex-shrink: 0; }
.book-body { flex: 1; min-width: 0; }
.book-name { font-size: 16px; font-weight: 700; }
.book-meta { font-size: 13px; color: var(--muted); margin-top: 4px; display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.due-pill { background: var(--expense); color: #fff; border-radius: 999px; padding: 1px 8px; font-size: 12px; font-weight: 700; }
.caught-up { color: var(--income); }
.book-actions { display: flex; align-items: center; gap: 4px; }
.mini { background: none; border: none; color: var(--muted); cursor: pointer; font-size: 14px; padding: 5px 6px; border-radius: 8px; }
.mini:hover { background: var(--input); color: var(--text); }
.mini.danger:hover { color: var(--expense); }
.study-btn {
  margin-left: 4px; padding: 7px 12px; border: none; border-radius: 999px;
  background: var(--primary); color: #fff; font-size: 13px; font-weight: 700; cursor: pointer; white-space: nowrap;
}
.study-btn:hover { background: var(--primary-dark); }

.field label { display: block; font-size: 13px; color: var(--muted); margin-bottom: 5px; }
.swatches { display: flex; gap: 8px; flex-wrap: wrap; }
.swatch { width: 28px; height: 28px; border-radius: 50%; cursor: pointer; border: 2px solid transparent; }
.swatch.active { border-color: var(--text); transform: scale(1.1); }
.sheet-save {
  margin-top: 4px; padding: 13px; border: none; background: var(--primary); color: #fff;
  border-radius: 11px; font-size: 16px; font-weight: 700; cursor: pointer;
}
.sheet-save:disabled { opacity: .5; cursor: not-allowed; }
</style>
