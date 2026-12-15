<template>
  <div>
    <div class="more-subhead">
      <button class="page-back" @click="$router.push('/books')" :aria-label="$t('common.back')">‹</button>
      <h2 class="view-title">{{ bookName || $t('word.title') }}</h2>
      <button class="fill-btn" :disabled="backfilling" @click="backfillExamples">
        {{ backfilling ? $t('word.backfilling', { n: backfillCount }) : '🪄 ' + $t('word.backfill') }}
      </button>
      <button class="add-btn" @click="openAdd" :aria-label="$t('word.add')">＋</button>
    </div>

    <div v-if="loading" class="sk-wrap">
      <div v-for="i in 8" :key="i" class="skeleton sk-card"></div>
    </div>
    <div v-else-if="store.words.length === 0" class="empty">{{ $t('word.none') }}</div>

    <ul v-else class="word-list">
      <li v-for="w in shownWords" :key="w.id" class="card word-item">
        <div class="w-main" @click="$router.push({ name: 'word', params: { id: w.id } })">
          <div class="w-term-row">
            <span class="w-term">{{ w.term }}</span>
            <span v-if="w.phonetic" class="w-phon">{{ w.phonetic }}</span>
          </div>
          <div v-if="w.meaning" class="w-meaning">{{ w.meaning }}</div>
          <div v-if="w.example" class="w-example">{{ w.example }}</div>
          <div v-if="w.tags" class="w-tags">
            <span v-for="(tag, i) in tagList(w.tags)" :key="i" class="w-tag">{{ tag }}</span>
          </div>
        </div>
        <button class="del" @click="confirmDelete(w)" :aria-label="'Delete ' + w.term">🗑</button>
      </li>
    </ul>

    <button v-if="store.words.length > limit" class="load-more" @click="limit += 80">
      {{ $t('word.loadMore', { n: store.words.length - limit }) }}
    </button>

    <BottomSheet :visible="showSheet" :title="editingId ? $t('word.edit') : $t('word.add')" @close="showSheet = false">
      <div class="field">
        <label>{{ $t('word.term') }}</label>
        <div class="term-row">
          <input ref="termInput" v-model="form.term" maxlength="128" @keyup.enter="lookup" />
          <button class="lookup-btn" :disabled="!form.term.trim() || looking" @click="lookup">🔍 {{ $t('word.lookup') }}</button>
        </div>
      </div>
      <div class="field">
        <label>{{ $t('word.phonetic') }}</label>
        <input v-model="form.phonetic" maxlength="128" />
      </div>
      <div class="field">
        <label>{{ $t('word.meaning') }}</label>
        <input v-model="form.meaning" maxlength="512" />
      </div>
      <div class="field">
        <label>{{ $t('word.example') }}</label>
        <input v-model="form.example" maxlength="512" />
      </div>
      <div class="field">
        <label>{{ $t('word.tags') }}</label>
        <input v-model="form.tags" maxlength="255" :placeholder="$t('word.tagsPh')" />
      </div>
      <button class="sheet-save" :disabled="!form.term.trim()" @click="submit">
        {{ editingId ? $t('word.saveBtn') : $t('word.addBtn') }}
      </button>
    </BottomSheet>
  </div>
</template>

<script>
import BottomSheet from '../components/BottomSheet.vue'
import api from '../api'
import { toast } from '../toast'
import { useWordsStore } from '../stores/words'
import { useWordbooksStore } from '../stores/wordbooks'
import { confirmDialog } from '../confirm'
import { t } from '../i18n'

function blank() { return { term: '', phonetic: '', meaning: '', example: '', tags: '' } }

export default {
  name: 'WordsView',
  components: { BottomSheet },
  setup() {
    return { store: useWordsStore(), books: useWordbooksStore() }
  },
  data() {
    return { showSheet: false, editingId: null, looking: false, form: blank(), limit: 80, loading: true, backfilling: false, backfillCount: 0 }
  },
  computed: {
    bookId() { return Number(this.$route.params.id) },
    bookName() {
      const b = this.books.byId(this.bookId)
      return b ? b.name : ''
    },
    shownWords() { return this.store.words.slice(0, this.limit) }
  },
  methods: {
    tagList(tags) { return (tags || '').split(',').map(s => s.trim()).filter(Boolean) },
    async lookup() {
      const term = this.form.term.trim()
      if (!term || this.looking) return
      this.looking = true
      try {
        const [d, ex] = await Promise.all([
          api.lookup(term).catch(() => null),
          api.example(term).catch(() => ({}))
        ])
        if (d && d.word) {
          if (d.phonetic) this.form.phonetic = d.phonetic
          if (d.translation) this.form.meaning = d.translation.replace(/\r?\n/g, '; ')
        } else if (!(ex && ex.example)) {
          toast.info(t('word.lookupNotFound'))
        }
        if (ex && ex.example && !this.form.example.trim()) this.form.example = ex.example
      } finally {
        this.looking = false
      }
    },
    async backfillExamples() {
      if (this.backfilling) return
      this.backfilling = true
      this.backfillCount = 0
      let afterId = 0
      try {
        for (;;) {
          const r = await api.backfillExamples(this.bookId, afterId, 15)
          this.backfillCount += r.filled
          afterId = r.lastId
          if (r.done) break
        }
        if (this.backfillCount > 0) {
          await this.store.load(this.bookId)
          toast.success(t('word.backfillDone', { n: this.backfillCount }))
        } else {
          toast.info(t('word.backfillNone'))
        }
      } catch (e) {
        // interceptor showed the error
      } finally {
        this.backfilling = false
      }
    },
    openAdd() {
      this.editingId = null
      this.form = blank()
      this.showSheet = true
      this.$nextTick(() => { if (this.$refs.termInput) this.$refs.termInput.focus() })
    },
    openEdit(w) {
      this.editingId = w.id
      this.form = { term: w.term, phonetic: w.phonetic || '', meaning: w.meaning || '', example: w.example || '', tags: w.tags || '' }
      this.showSheet = true
    },
    async submit() {
      const term = this.form.term.trim()
      if (!term) return
      const payload = {
        term,
        phonetic: this.form.phonetic.trim(),
        meaning: this.form.meaning.trim(),
        example: this.form.example.trim(),
        tags: this.form.tags.trim()
      }
      if (this.editingId) await this.store.update(this.editingId, payload)
      else await this.store.add(payload)
      this.showSheet = false
    },
    async confirmDelete(w) {
      const ok = await confirmDialog(t('word.confirmDelete', { name: w.term }), { danger: true, confirmText: t('common.delete') })
      if (ok) this.store.remove(w.id)
    }
  },
  async mounted() {
    if (this.books.books.length === 0) await this.books.load()
    this.loading = true
    await this.store.load(this.bookId)
    this.loading = false
  }
}
</script>

<style scoped>
.more-subhead { display: flex; align-items: center; gap: 10px; margin: 4px 0 14px; }
.more-subhead .view-title { margin: 0; flex: 1; }
.add-btn {
  width: 34px; height: 34px; flex-shrink: 0; border-radius: 50%;
  background: var(--primary); color: #fff; border: none;
  font-size: 22px; line-height: 1; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
}
.add-btn:hover { background: var(--primary-dark); }
.fill-btn {
  flex-shrink: 0; padding: 6px 11px; border: 1px solid var(--border); background: var(--input);
  color: var(--muted); border-radius: 999px; font-size: 12px; font-weight: 600; cursor: pointer; white-space: nowrap;
}
.fill-btn:hover:not(:disabled) { border-color: var(--primary); color: var(--primary); }
.fill-btn:disabled { opacity: .7; cursor: default; }

.word-list { list-style: none; display: flex; flex-direction: column; gap: 8px; }
.word-item { display: flex; align-items: flex-start; gap: 10px; padding: 12px 14px; }
.w-main { flex: 1; min-width: 0; cursor: pointer; }
.w-term-row { display: flex; align-items: baseline; gap: 8px; flex-wrap: wrap; }
.w-term { font-size: 16px; font-weight: 700; }
.w-phon { font-size: 13px; color: var(--muted); }
.w-meaning { font-size: 14px; margin-top: 3px; }
.w-example { font-size: 13px; color: var(--muted); margin-top: 3px; font-style: italic; }
.w-tags { display: flex; gap: 6px; flex-wrap: wrap; margin-top: 6px; }
.w-tag { font-size: 11px; background: var(--input); color: var(--muted); border-radius: 999px; padding: 2px 8px; }
.load-more {
  width: 100%; margin-top: 10px; padding: 12px; border: 1px solid var(--border); background: var(--input);
  color: var(--muted); border-radius: 12px; font-size: 14px; font-weight: 600; cursor: pointer;
}
.load-more:hover { border-color: var(--primary); color: var(--primary); }
.del { background: none; border: none; color: var(--muted); cursor: pointer; font-size: 15px; padding: 4px 6px; border-radius: 8px; flex-shrink: 0; }
.del:hover { background: var(--input); color: var(--expense); }

.field label { display: block; font-size: 13px; color: var(--muted); margin-bottom: 5px; }
.term-row { display: flex; gap: 8px; }
.term-row input { flex: 1; }
.lookup-btn {
  flex-shrink: 0; padding: 0 12px; border: 1px solid var(--primary); background: var(--input);
  color: var(--primary); border-radius: 10px; font-size: 13px; font-weight: 600; cursor: pointer; white-space: nowrap;
}
.lookup-btn:disabled { opacity: .5; cursor: not-allowed; }
.sheet-save {
  margin-top: 4px; padding: 13px; border: none; background: var(--primary); color: #fff;
  border-radius: 11px; font-size: 16px; font-weight: 700; cursor: pointer;
}
.sheet-save:disabled { opacity: .5; cursor: not-allowed; }
</style>
