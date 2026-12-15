<template>
  <div>
    <div class="more-subhead">
      <button class="page-back" @click="$router.back()" :aria-label="$t('common.back')">‹</button>
      <h2 class="view-title">{{ $t('word.detail') }}</h2>
      <button class="mini danger" @click="confirmDelete" :aria-label="$t('common.delete')">🗑</button>
      <button class="mini" @click="openEdit" :aria-label="$t('common.edit')">✎</button>
    </div>

    <div v-if="!word" class="app-loading"><span class="spinner"></span></div>

    <template v-else>
      <div class="card head-card">
        <div class="term">{{ word.term }}</div>
        <div class="term-sub">
          <span v-if="word.phonetic" class="phon">{{ word.phonetic }}</span>
          <button class="speak" @click="speak(word.term)" aria-label="Play">🔊</button>
        </div>
        <div v-if="word.tags" class="tags">
          <span v-for="(tag, i) in tagList(word.tags)" :key="i" class="tag">{{ tag }}</span>
        </div>
      </div>

      <div class="card sec" v-if="word.meaning">
        <div class="sec-label">{{ $t('word.meaning') }}</div>
        <div class="meaning">{{ word.meaning }}</div>
      </div>

      <div class="card sec" v-if="word.example">
        <div class="sec-label">{{ $t('word.example') }}</div>
        <div class="example">{{ word.example }}</div>
      </div>

      <div class="card sec" v-if="forms.length">
        <div class="sec-label">{{ $t('word.forms') }}</div>
        <div class="forms">
          <span v-for="(f, i) in forms" :key="i" class="form"><b>{{ f.label }}</b> {{ f.value }}</span>
        </div>
      </div>

      <div class="card sec" v-if="dict && dict.definition">
        <div class="sec-label">{{ $t('word.enDef') }}</div>
        <div class="endef">{{ dict.definition }}</div>
      </div>

      <div class="card sec srs">
        <div class="mem-top">
          <span class="sec-label">{{ $t('word.memory') }}</span>
          <span v-if="word.mastered" class="mem-stage done">{{ $t('word.masteredBadge') }} ✓</span>
          <span v-else class="mem-stage">{{ $t('word.stage', { n: stage, total: 8 }) }}</span>
        </div>
        <template v-if="word.mastered">
          <div class="mastered-hint">{{ $t('word.masteredHint') }}</div>
        </template>
        <template v-else>
          <div class="seg-bar">
            <span v-for="i in 8" :key="i" class="seg" :class="{ on: i <= stage }"></span>
          </div>
          <div class="srs-row"><span>{{ $t('word.due') }}</span><b>{{ dueLabel }}</b></div>
          <div class="srs-row" v-if="word.wrong"><span>{{ $t('study.mistakes') }}</span><b class="wrong">✔</b></div>
        </template>
      </div>

      <button class="master-btn" :class="{ on: word.mastered }" @click="toggleMaster">
        {{ word.mastered ? $t('word.unmaster') : $t('word.markMastered') }}
      </button>
    </template>

    <BottomSheet :visible="showEdit" :title="$t('word.edit')" @close="showEdit = false">
      <div class="field"><label>{{ $t('word.term') }}</label><input v-model="form.term" maxlength="128" /></div>
      <div class="field"><label>{{ $t('word.phonetic') }}</label><input v-model="form.phonetic" maxlength="128" /></div>
      <div class="field"><label>{{ $t('word.meaning') }}</label><input v-model="form.meaning" maxlength="512" /></div>
      <div class="field"><label>{{ $t('word.example') }}</label><input v-model="form.example" maxlength="512" /></div>
      <div class="field"><label>{{ $t('word.tags') }}</label><input v-model="form.tags" maxlength="255" /></div>
      <button class="sheet-save" :disabled="!form.term.trim()" @click="save">{{ $t('word.saveBtn') }}</button>
    </BottomSheet>
  </div>
</template>

<script>
import BottomSheet from '../components/BottomSheet.vue'
import api from '../api'
import { toast } from '../toast'
import { speakWord } from '../speak'
import { confirmDialog } from '../confirm'
import { t } from '../i18n'

const FORM_LABELS = { p: '过去式', d: '过去分词', i: '现在分词', '3': '第三人称单数', r: '比较级', t: '最高级', s: '复数' }

export default {
  name: 'WordDetailView',
  components: { BottomSheet },
  data() {
    return { word: null, dict: null, showEdit: false, form: {} }
  },
  computed: {
    id() { return Number(this.$route.params.id) },
    stage() { return Math.min(this.word ? (this.word.reps || 0) : 0, 8) },
    dueLabel() {
      if (!this.word || !this.word.dueDate) return this.$t('word.new')
      return this.word.dueDate
    },
    forms() {
      const ex = this.dict && this.dict.exchange
      if (!ex) return []
      const out = []
      for (const part of ex.split('/')) {
        const idx = part.indexOf(':')
        if (idx < 0) continue
        const code = part.slice(0, idx)
        const val = part.slice(idx + 1).trim()
        if (val && FORM_LABELS[code]) out.push({ label: FORM_LABELS[code], value: val })
      }
      return out
    }
  },
  methods: {
    tagList(tags) { return (tags || '').split(',').map(s => s.trim()).filter(Boolean) },
    speak(text) { speakWord(text) },
    openEdit() {
      const w = this.word
      this.form = { term: w.term, phonetic: w.phonetic || '', meaning: w.meaning || '', example: w.example || '', tags: w.tags || '' }
      this.showEdit = true
    },
    async save() {
      const term = this.form.term.trim()
      if (!term) return
      await api.updateWord(this.id, {
        term, phonetic: this.form.phonetic.trim(), meaning: this.form.meaning.trim(),
        example: this.form.example.trim(), tags: this.form.tags.trim()
      })
      this.showEdit = false
      await this.load()
    },
    async toggleMaster() {
      try {
        this.word = this.word.mastered ? await api.unmaster(this.id) : await api.master(this.id)
        toast.success(this.word.mastered ? t('study.masteredToast') : t('word.unmaster'))
      } catch (e) { /* interceptor toasts */ }
    },
    async confirmDelete() {
      const ok = await confirmDialog(t('word.confirmDelete', { name: this.word.term }), { danger: true, confirmText: t('common.delete') })
      if (ok) { await api.deleteWord(this.id); this.$router.back() }
    },
    async load() {
      try {
        this.word = await api.getWord(this.id)
        this.speak(this.word.term)
        this.dict = await api.lookup(this.word.term)
      } catch (e) { /* interceptor toasts */ }
    }
  },
  mounted() { this.load() }
}
</script>

<style scoped>
.more-subhead { display: flex; align-items: center; gap: 8px; margin: 4px 0 14px; }
.more-subhead .view-title { margin: 0; flex: 1; }
.mini { background: none; border: none; color: var(--muted); cursor: pointer; font-size: 15px; padding: 5px 7px; border-radius: 8px; }
.mini:hover { background: var(--input); color: var(--text); }
.mini.danger:hover { color: var(--expense); }

.head-card { text-align: center; }
.term { font-size: 32px; font-weight: 800; }
.term-sub { display: flex; align-items: center; justify-content: center; gap: 10px; margin-top: 8px; }
.phon { font-size: 15px; color: var(--muted); }
.speak { width: 38px; height: 38px; border-radius: 50%; border: 1px solid var(--border); background: var(--input); color: var(--text); font-size: 17px; cursor: pointer; }
.tags { display: flex; gap: 6px; flex-wrap: wrap; justify-content: center; margin-top: 12px; }
.tag { font-size: 11px; background: var(--input); color: var(--muted); border-radius: 999px; padding: 2px 8px; }

.sec { margin-top: 12px; }
.sec-label { font-size: 12px; font-weight: 700; color: var(--muted); letter-spacing: .04em; margin-bottom: 6px; }
.meaning { font-size: 16px; line-height: 1.6; white-space: pre-line; }
.example { font-size: 14px; color: var(--muted); font-style: italic; line-height: 1.5; white-space: pre-line; }
.endef { font-size: 14px; color: var(--muted); line-height: 1.5; }
.forms { display: flex; flex-wrap: wrap; gap: 10px; font-size: 14px; }
.form b { color: var(--muted); font-weight: 600; margin-right: 4px; }

.srs { margin-top: 12px; }
.mem-top { display: flex; align-items: baseline; justify-content: space-between; margin-bottom: 10px; }
.mem-top .sec-label { margin: 0; }
.mem-stage { font-family: ui-monospace, monospace; font-size: 13px; font-weight: 700; color: var(--primary); }
.mem-stage.done { color: var(--income); }
.mastered-hint { font-size: 14px; color: var(--income); font-weight: 600; }
.master-btn {
  width: 100%; margin-top: 12px; padding: 13px; border: 1px solid var(--income); background: transparent;
  color: var(--income); border-radius: 11px; font-size: 15px; font-weight: 700; cursor: pointer;
}
.master-btn:hover { background: var(--income); color: #fff; }
.master-btn.on { border-color: var(--border); color: var(--muted); }
.master-btn.on:hover { background: var(--input); color: var(--text); }
.seg-bar { display: flex; gap: 4px; margin-bottom: 12px; }
.seg { flex: 1; height: 8px; border-radius: 3px; background: var(--input); transition: background .25s; }
.seg.on { background: var(--primary); }
.srs-row { display: flex; justify-content: space-between; font-size: 14px; padding: 5px 0; color: var(--muted); }
.srs-row b { color: var(--text); }
.srs-row .wrong { color: var(--expense); }

.field label { display: block; font-size: 13px; color: var(--muted); margin-bottom: 5px; }
.field { margin-bottom: 4px; }
.sheet-save { margin-top: 4px; padding: 13px; border: none; background: var(--primary); color: #fff; border-radius: 11px; font-size: 16px; font-weight: 700; cursor: pointer; }
.sheet-save:disabled { opacity: .5; }
</style>
