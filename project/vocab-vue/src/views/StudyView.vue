<template>
  <div class="study-page">
    <div class="view-head">
      <h2 class="view-title">{{ $t('study.title') }}</h2>
      <select v-model="scope" class="scope" @change="reload()">
        <option value="">{{ $t('study.allBooks') }}</option>
        <option value="wrong">{{ $t('study.mistakes') }}</option>
        <option v-for="b in books.books" :key="b.id" :value="String(b.id)">{{ b.name }}</option>
      </select>
    </div>

    <div class="mode-seg">
      <button :class="{ active: mode === 'recognize' }" @click="setMode('recognize')">{{ $t('study.modeRecognize') }}</button>
      <button :class="{ active: mode === 'reverse' }" @click="setMode('reverse')">{{ $t('study.modeReverse') }}</button>
      <button :class="{ active: mode === 'spell' }" @click="setMode('spell')">{{ $t('study.modeSpell') }}</button>
    </div>

    <div v-if="loading" class="study-wrap">
      <div class="skeleton sk-prompt"></div>
      <div class="options-grid">
        <div v-for="i in 4" :key="i" class="skeleton"></div>
      </div>
    </div>

    <div v-else-if="!current" class="done-box">
      <template v-if="finished">
        <div class="confetti" aria-hidden="true">
          <i v-for="n in 16" :key="n" class="conf" :style="confStyle(n)"></i>
        </div>
        <div class="result-ring">
          <svg viewBox="0 0 120 120">
            <circle class="rr-track" cx="60" cy="60" r="52" fill="none" stroke-width="10" />
            <circle
              class="rr-prog" cx="60" cy="60" r="52" fill="none" stroke-width="10" stroke-linecap="round"
              :stroke-dasharray="ringC" :stroke-dashoffset="ringC * (1 - displayPct / 100)"
              transform="rotate(-90 60 60)"
            />
          </svg>
          <div class="rr-center"><span class="rr-pct">{{ displayPct }}%</span><span class="rr-lbl">{{ $t('study.accuracy') }}</span></div>
        </div>
        <div class="result-title">{{ $t('study.done') }}</div>
        <div class="result-line">{{ $t('study.score', { right: right, total: sessionTotal }) }}</div>
        <button v-if="scope === 'wrong'" class="btn-primary" @click="reload()">{{ $t('study.again2') }}</button>
        <button v-else-if="!exhausted" class="btn-primary" @click="studyMore">{{ $t('study.more') }}</button>
        <button class="btn-ghost" @click="$router.push('/today')">{{ $t('common.done') }}</button>
      </template>
      <template v-else>
        <div class="done-emoji">🎉</div>
        <p>{{ scope === 'wrong' ? $t('study.noMistakes') : (exhausted ? $t('study.noMore') : $t('study.noDue')) }}</p>
        <button v-if="scope !== 'wrong' && !exhausted" class="btn-primary" @click="studyMore">{{ $t('study.more') }}</button>
        <button class="btn-ghost" @click="$router.push('/today')">{{ $t('common.done') }}</button>
      </template>
    </div>

    <div v-else class="study-wrap">
      <div class="study-top">
        <span class="remaining">{{ $t('study.remaining', { n: questions.length - i }) }}</span>
        <button v-if="!answered && !preview" class="i-know" @click="iKnow">{{ $t('study.iKnow') }}</button>
      </div>

      <div v-if="preview" class="prompt preview">
        <span class="remaining">{{ $t('study.newWord') }}</span>
        <div class="p-term">{{ current.term }}</div>
        <div v-if="current.phonetic" class="p-phon">{{ current.phonetic }}</div>
        <button class="speak-btn" @click="speakCurrent" aria-label="Play">🔊</button>
        <div class="p-meaning">{{ current.meaning }}</div>
        <div v-if="current.example" class="ex-reveal">{{ current.example }}</div>
        <button class="btn-primary start-quiz" @click="beginQuiz">{{ $t('study.beginQuiz') }}</button>
      </div>

      <template v-else>
        <div class="prompt">
          <template v-if="mode === 'recognize'">
            <div class="p-term">{{ current.term }}</div>
            <div v-if="current.phonetic" class="p-phon">{{ current.phonetic }}</div>
            <button class="speak-btn" @click="speakCurrent" aria-label="Play">🔊</button>
          </template>
          <template v-else>
            <div v-if="current.meaning" class="p-meaning">{{ shortMeaning(current.meaning) }}</div>
            <button v-else class="speak-btn" @click="speakCurrent" aria-label="Play">🔊</button>
            <div v-if="answered" class="p-answer">
              {{ current.term }}
              <button class="speak-inline" @click="speakCurrent" aria-label="Play">🔊</button>
            </div>
          </template>
          <div v-if="answered && current.example" class="ex-reveal">{{ current.example }}</div>
        </div>

        <div v-if="spelling" class="spell">
          <input
            ref="spellInput" v-model="typed" class="spell-input" :class="spellClass"
            :disabled="answered" :placeholder="$t('study.typePlaceholder')" autocapitalize="off" autocomplete="off"
            @keyup.enter="checkSpell"
          />
          <button v-if="!answered" class="btn-primary" :disabled="!typed.trim()" @click="checkSpell">{{ $t('study.checkAnswer') }}</button>
        </div>

        <div v-else class="options-grid">
          <button
            v-for="(opt, idx) in choices"
            :key="idx"
            class="option"
            :class="optionClass(opt)"
            :disabled="answered"
            @click="choose(opt)"
          >{{ mode === 'recognize' ? shortMeaning(opt) : opt }}</button>
        </div>

        <div v-if="answered && nextDays !== null" class="next-hint">
          {{ nextDays === 0 ? $t('study.relearn') : $t('study.nextDays', { n: nextDays }) }}
        </div>
        <button v-if="answered && !lastCorrect" class="btn-primary next" @click="next">{{ $t('study.next') }}</button>
      </template>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../toast'
import { tap, buzz } from '../haptics'
import { speakWord } from '../speak'
import { useWordbooksStore } from '../stores/wordbooks'

export default {
  name: 'StudyView',
  setup() {
    return { books: useWordbooksStore() }
  },
  data() {
    return {
      scope: this.$route && this.$route.query && this.$route.query.book ? String(this.$route.query.book) : '',
      mode: localStorage.getItem('vocab-quiz-mode') || 'recognize',
      previewSeen: false, questions: [], sessionTotal: 0, i: 0, chosen: null, answered: false, typed: '', exhausted: false,
      loading: true, finished: false, right: 0, lastCorrect: false, nextDays: null,
      displayPct: 0, ringC: 2 * Math.PI * 52
    }
  },
  watch: {
    finished(v) { if (v) this.runResult() }
  },
  computed: {
    resultPct() { return this.sessionTotal ? Math.round((this.right / this.sessionTotal) * 100) : 0 },
    current() { return this.questions[this.i] || null },
    preview() {
      return this.current?.fresh && !this.current._relearn && !this.previewSeen
    },
    spelling() { return this.mode === 'spell' },
    choices() {
      if (!this.current || this.spelling) return []
      const reverse = this.mode === 'reverse'
      const options = (reverse ? this.current.termOptions : this.current.options) || []
      const label = value => (reverse ? value.trim() : this.shortMeaning(value)).toLowerCase()
      const unique = new Map([[label(this.correctValue), this.correctValue]])
      for (const value of options) {
        if (value && label(value) && !unique.has(label(value))) unique.set(label(value), value)
      }
      if (options.length === 4 && unique.size === 4 && options.includes(this.correctValue)) return options

      // Older servers can return a partial question. Keep the selected quiz mode.
      const reserve = reverse
        ? ['camera', 'garden', 'elephant', 'notebook', 'bicycle', 'rainbow']
        : ['相机', '花园', '大象', '笔记本', '自行车', '彩虹']
      for (const value of reserve) {
        if (unique.size >= 4) break
        if (!unique.has(label(value))) unique.set(label(value), value)
      }
      const result = [...unique.values()].slice(0, 4)
      for (let i = result.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1))
        ;[result[i], result[j]] = [result[j], result[i]]
      }
      return result
    },
    correctValue() {
      if (!this.current) return ''
      return this.mode === 'reverse' ? this.current.term : this.current.meaning
    },
    spellClass() {
      if (!this.answered) return ''
      return this.lastCorrect ? 'correct' : 'wrong'
    }
  },
  methods: {
    speak(text) { speakWord(text) },
    speakCurrent() { if (this.current) speakWord(this.current.term) },
    confStyle(n) {
      const angle = (n / 16) * 360
      const dist = 60 + (n % 4) * 26
      const colors = ['var(--primary)', 'var(--income)', 'var(--expense)', '#f5a94b']
      const dx = Math.round(Math.cos(angle * Math.PI / 180) * dist)
      const dy = Math.round(Math.sin(angle * Math.PI / 180) * dist)
      return {
        '--dx': dx + 'px', '--dy': dy + 'px',
        background: colors[n % 4],
        animationDelay: (n % 5) * 0.03 + 's'
      }
    },
    runResult() {
      const target = this.resultPct
      this.displayPct = 0
      if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
        this.displayPct = target
        return
      }
      tap(20)
      const steps = 28
      let step = 0
      clearInterval(this._ri)
      this._ri = setInterval(() => {
        step++
        this.displayPct = Math.round((target * step) / steps)
        if (step >= steps) { this.displayPct = target; clearInterval(this._ri) }
      }, 22)
    },
    shortMeaning(text) {
      if (!text) return ''
      const parts = String(text).split(/[\n;；]/).map(s => s.trim()).filter(Boolean)
      return parts.slice(0, 2).join('；') || String(text).trim()
    },
    setMode(m) {
      this.mode = m
      localStorage.setItem('vocab-quiz-mode', m)
      this.reload()
    },
    optionClass(opt) {
      if (!this.answered) return ''
      if (opt === this.correctValue) return 'correct'
      if (opt === this.chosen) return 'wrong'
      return 'dim'
    },
    async reload(extra = false) {
      this.loading = true
      this.finished = false
      this.i = 0
      this.right = 0
      if (!extra) this.exhausted = false
      this.resetCard()
      try {
        const params = {}
        if (this.scope === 'wrong') params.wrong = true
        else if (this.scope) params.wordbookId = Number(this.scope)
        if (extra) params.extra = true
        this.questions = await api.quiz(params)
        this.sessionTotal = this.questions.length
        this.afterShow()
      } catch (e) {
        this.questions = []
      } finally {
        this.loading = false
      }
    },
    async studyMore() {
      await this.reload(true)
      if (!this.questions.length) this.exhausted = true
    },
    resetCard() {
      this.previewSeen = false
      this.chosen = null
      this.answered = false
      this.typed = ''
      this.lastCorrect = false
      this.nextDays = null
    },
    beginQuiz() {
      this.previewSeen = true
      this.afterShow()
    },
    afterShow() {
      if (!this.current) return
      if (this.preview || (!this.spelling && this.mode === 'recognize')) this.speakCurrent()
      if (!this.preview && this.spelling) this.$nextTick(() => { if (this.$refs.spellInput) this.$refs.spellInput.focus() })
    },
    grade(correct) {
      this.answered = true
      this.lastCorrect = correct
      const firstTry = !this.current._relearn
      if (correct) { if (firstTry) this.right++; tap(14) } else { buzz([0, 30, 40, 30]) }
      this.nextDays = null
      api.grade(this.current.id, correct ? 'good' : 'again')
        .then(w => { this.nextDays = w.intervalDays }).catch(() => {})
      if (!correct) {
        this.questions.push({ ...this.current, _relearn: true })
      } else {
        const at = this.i
        const delay = this.current.example ? 1800 : 800
        setTimeout(() => { if (this.i === at && this.answered) this.next() }, delay)
      }
    },
    choose(opt) {
      if (this.preview || this.spelling || this.answered || !this.current) return
      this.chosen = opt
      this.grade(opt === this.correctValue)
    },
    checkSpell() {
      if (this.preview || !this.spelling || this.answered || !this.current || !this.typed.trim()) return
      this.grade(this.typed.trim().toLowerCase() === (this.current.term || '').toLowerCase())
    },
    async iKnow() {
      if (!this.current || this.answered) return
      tap(14)
      const cur = this.current
      try {
        await api.master(cur.id)
        toast.success(this.$t('study.masteredToast'))
      } catch (e) { /* handled by interceptor */ }
      if (!cur._relearn) this.sessionTotal = Math.max(0, this.sessionTotal - 1)
      this.questions.splice(this.i, 1)
      this.resetCard()
      if (this.i >= this.questions.length) {
        this.finished = this.sessionTotal > 0
      } else {
        this.afterShow()
      }
    },
    next() {
      this.i++
      this.resetCard()
      if (this.i >= this.questions.length) {
        this.finished = true
        this.books.load()
      } else {
        this.afterShow()
      }
    }
  },
  async mounted() {
    if (this.books.books.length === 0) this.books.load()
    await this.reload()
  },
  beforeUnmount() {
    clearInterval(this._ri)
  }
}
</script>

<style scoped>
.study-page { height: 100%; display: flex; flex-direction: column; }
.view-head { display: flex; align-items: center; gap: 10px; margin: 4px 0 10px; flex-shrink: 0; }
.view-head .view-title { margin: 0; flex: 1; }
.scope { width: auto; max-width: 55%; padding: 7px 10px; font-size: 13px; border-radius: 9px; }

.mode-seg { display: flex; gap: 6px; margin-bottom: 12px; flex-shrink: 0; }
.mode-seg button {
  flex: 1; padding: 7px; border: 1px solid var(--border); background: var(--input);
  color: var(--muted); border-radius: 9px; font-size: 13px; font-weight: 600; cursor: pointer;
}
.mode-seg button.active { background: var(--primary); color: #fff; border-color: var(--primary); }

.done-box { position: relative; text-align: center; padding: 40px 16px; color: var(--muted); overflow: hidden; }
.done-emoji { font-size: 44px; margin-bottom: 8px; }
.done-box p { margin-bottom: 12px; }
.done-box .btn-primary { margin-top: 16px; }
.btn-ghost { margin-top: 10px; padding: 11px 18px; border: 1px solid var(--border); background: transparent; color: var(--muted); border-radius: 11px; font-size: 14px; font-weight: 600; cursor: pointer; }
.btn-ghost:hover { border-color: var(--primary); color: var(--primary); }

.result-ring { position: relative; width: 168px; height: 168px; margin: 10px auto 4px; animation: ring-pop .4s cubic-bezier(.34,1.56,.64,1); }
.result-ring svg { width: 100%; height: 100%; display: block; }
.rr-track { stroke: var(--input); }
.rr-prog { stroke: var(--primary); transition: stroke-dashoffset .1s linear; }
.rr-center { position: absolute; inset: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.rr-pct { font-size: 40px; font-weight: 800; color: var(--text); font-variant-numeric: tabular-nums; }
.rr-lbl { font-size: 12px; color: var(--muted); margin-top: 2px; }
.result-title { font-size: 20px; font-weight: 800; color: var(--text); margin-top: 8px; }
.result-line { font-size: 14px; color: var(--muted); margin-top: 4px; }
@keyframes ring-pop { from { transform: scale(.8); opacity: .4; } to { transform: scale(1); opacity: 1; } }

.confetti { position: absolute; inset: 0; pointer-events: none; }
.conf {
  position: absolute; left: 50%; top: 40%; width: 9px; height: 9px; border-radius: 2px;
  animation: confburst .85s ease-out forwards;
}
@keyframes confburst {
  0% { transform: translate(-50%, -50%) scale(.2); opacity: 1; }
  100% { transform: translate(calc(-50% + var(--dx)), calc(-50% + var(--dy))) scale(1); opacity: 0; }
}
@media (prefers-reduced-motion: reduce) {
  .confetti { display: none; }
  .result-ring { animation: none; }
}

.study-wrap { flex: 1; min-height: 0; display: flex; flex-direction: column; padding-bottom: 4px; }
.ex-reveal { margin-top: 12px; font-size: 13px; color: var(--muted); font-style: italic; line-height: 1.5; white-space: pre-line; max-width: 320px; animation: teach-in .2s ease; }
@keyframes teach-in { from { opacity: 0; } to { opacity: 1; } }
.study-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; flex-shrink: 0; min-height: 26px; }
.remaining { font-size: 13px; color: var(--muted); }
.i-know {
  border: 1px solid var(--border); background: var(--input); color: var(--muted);
  border-radius: 999px; padding: 5px 12px; font-size: 12px; font-weight: 600; cursor: pointer;
}
.i-know:hover { border-color: var(--income); color: var(--income); }
.prompt {
  flex: 1; min-height: 0;
  padding: 12px; text-align: center; margin-bottom: 14px;
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10px;
}
.prompt.preview { overflow-y: auto; justify-content: safe center; overflow-wrap: anywhere; }
.preview .start-quiz { margin-top: 12px; width: min(100%, 320px); flex-shrink: 0; }
.sk-prompt { flex: 1; min-height: 0; margin-bottom: 14px; border-radius: 18px; }
.p-term { font-size: clamp(40px, 12vw, 56px); font-weight: 700; letter-spacing: -0.03em; line-height: 1; }
.p-phon { font-family: var(--mono, ui-monospace); font-size: 14px; color: var(--muted); }
.p-meaning { font-size: 26px; font-weight: 700; letter-spacing: -0.01em; line-height: 1.35; }
.p-answer { font-size: 20px; font-weight: 800; color: var(--income); margin-top: 8px; display: flex; align-items: center; gap: 8px; }
.speak-btn { margin-top: 6px; width: 44px; height: 44px; border-radius: 50%; border: 1px solid var(--border); background: var(--input); color: var(--text); font-size: 20px; cursor: pointer; }
.speak-btn:hover { border-color: var(--primary); }
.speak-inline { width: 32px; height: 32px; border-radius: 50%; border: 1px solid var(--border); background: var(--input); color: var(--text); font-size: 15px; cursor: pointer; }

.options-grid { flex: 1; min-height: 0; display: grid; grid-template-columns: 1fr 1fr; grid-template-rows: 1fr 1fr; gap: 12px; }
.option {
  min-height: 0; padding: 14px; border: 1.5px solid var(--border); background: var(--card);
  color: var(--text); border-radius: 16px; font-size: 18px; font-weight: 600; letter-spacing: -0.01em;
  cursor: pointer; transition: border-color .12s, color .12s, transform .1s;
  display: flex; align-items: center; justify-content: center; text-align: center; word-break: break-word; overflow: hidden;
}
.option:hover:not(:disabled) { border-color: var(--primary); transform: translateY(-1px); }
.option:disabled { cursor: default; }
.option.correct { border-color: var(--income); color: var(--income); }
.option.wrong { border-color: var(--expense); color: var(--expense); }
.option.dim { opacity: .35; }

.spell { display: flex; flex-direction: column; gap: 12px; }
.spell-input { text-align: center; font-size: 20px; padding: 14px; letter-spacing: .04em; }
.spell-input.correct { border-color: var(--income); color: var(--income); }
.spell-input.wrong { border-color: var(--expense); color: var(--expense); }

.btn-primary { padding: 13px; border: none; background: var(--primary); color: #fff; border-radius: 11px; font-size: 16px; font-weight: 700; cursor: pointer; }
.btn-primary:hover:not(:disabled) { background: var(--primary-dark); }
.btn-primary:disabled { opacity: .5; cursor: not-allowed; }
.next { margin-top: 14px; }
.next-hint { text-align: center; font-size: 13px; color: var(--income); font-weight: 600; margin-top: 12px; }
</style>
