import { reactive } from 'vue'

const LANG_KEY = 'vocab-lang'

function initialLang() {
  const saved = localStorage.getItem(LANG_KEY)
  if (saved === 'en' || saved === 'zh') return saved
  return (navigator.language || '').toLowerCase().startsWith('zh') ? 'zh' : 'en'
}

export const localeState = reactive({ lang: initialLang() })

export function setLang(lang) {
  localeState.lang = lang === 'zh' ? 'zh' : 'en'
  localStorage.setItem(LANG_KEY, localeState.lang)
}

const dict = {
  en: {
    'app.title': 'Vocab',
    'nav.today': 'Today', 'nav.study': 'Study', 'nav.books': 'Books', 'nav.me': 'Me',
    'today.hi': 'Welcome back,',
    'today.review': 'Review {n} words', 'today.allDone': 'All caught up 🎉',
    'today.start': 'Tap to start', 'today.addMore': 'Add words to start studying',
    'today.todo': 'Study {n} due words', 'today.plan': "Today's plan",
    'today.goal': 'Daily goal', 'today.goalUnit': 'words/day', 'today.goalTitle': 'Set your daily goal',

    'common.cancel': 'Cancel', 'common.save': 'Save', 'common.delete': 'Delete',
    'common.add': 'Add', 'common.edit': 'Edit', 'common.back': 'Back', 'common.done': 'Done',

    'login.title': 'Vocab', 'login.subtitle': 'Spaced-repetition vocabulary',
    'login.username': 'Username', 'login.password': 'Password',
    'login.login': 'Log in', 'login.register': 'Create account',
    'login.toRegister': 'No account? Register', 'login.toLogin': 'Have an account? Log in',
    'login.pwHint': 'At least 6 characters, with a letter and a number.',

    'book.title': 'Wordbooks', 'book.new': 'New wordbook', 'book.newName': 'Wordbook name',
    'book.editName': 'Rename wordbook', 'book.color': 'Color', 'book.addBtn': '＋ Add', 'book.saveBtn': '✓ Save',
    'book.none': 'No wordbooks yet — create one to start.',
    'book.words': '{n} words', 'book.due': '{n} due', 'book.allCaughtUp': 'All caught up',
    'book.confirmDelete': 'Delete "{name}" and all its words?', 'book.deleted': 'Wordbook deleted',
    'book.study': 'Study', 'book.manage': 'Words',
    'plan.title': 'Study plan', 'plan.perDay': 'Words / day', 'plan.total': 'Total words', 'plan.days': 'Days',
    'plan.remain': '{total} words', 'plan.estimate': '~{days} days · finish by {date}',
    'plan.doneAll': 'All words learned', 'plan.save': 'Save plan', 'plan.clear': 'Clear plan',
    'plan.saved': 'Plan saved', 'plan.card': '{n}/day · ~{days}d',

    'word.title': 'Words', 'word.add': 'Add word', 'word.edit': 'Edit word',
    'word.term': 'Word', 'word.phonetic': 'Phonetic', 'word.meaning': 'Meaning',
    'word.example': 'Example', 'word.tags': 'Tags', 'word.tagsPh': 'e.g. n., exam',
    'word.addBtn': '＋ Add word', 'word.saveBtn': '✓ Save', 'word.none': 'No words yet.',
    'word.confirmDelete': 'Delete "{name}"?', 'word.saved': 'Word saved', 'word.deleted': 'Word deleted',
    'word.lookup': 'Look up', 'word.lookupNotFound': 'Not found in the dictionary',
    'word.loadMore': 'Show more ({n})',
    'word.backfill': 'Fill examples', 'word.backfilling': 'Filling {n}…',
    'word.backfillDone': 'Filled {n} example sentences', 'word.backfillNone': 'No words need examples',
    'word.detail': 'Word detail', 'word.forms': 'Word forms', 'word.enDef': 'English definition',
    'word.due': 'Next review', 'word.reps': 'Reviews',
    'word.memory': 'Memory curve', 'word.stage': 'Stage {n}/{total}', 'word.new': 'New (not studied)',
    'word.masteredBadge': 'Mastered', 'word.markMastered': '✓ Mark as mastered', 'word.unmaster': '↩ Back to review',
    'word.mastered2': 'Mastered', 'word.masteredHint': 'Graduated off the curve — no longer quizzed.',

    'study.title': 'Study', 'study.remaining': '{n} left', 'study.reveal': 'Show answer',
    'study.again': 'Again', 'study.hard': 'Hard', 'study.good': 'Good', 'study.easy': 'Easy',
    'study.noDue': 'Nothing due right now 🎉', 'study.done': 'Session complete 🎉',
    'study.pickBook': 'Pick a wordbook to study', 'study.allBooks': 'All wordbooks',
    'study.mistakes': 'Mistakes', 'study.noMistakes': 'No mistakes — nice! 🎉',
    'study.next': 'Next', 'study.score': 'Got {right}/{total} right', 'study.again2': 'Study again',
    'study.more': 'One more set', 'study.noMore': 'No more words for now 🎉',
    'study.nextDays': '✓ Next review in {n} days', 'study.relearn': "Wrong — you'll see it again this round",
    'study.modeRecognize': 'Word→Def', 'study.modeReverse': 'Def→Word', 'study.modeSpell': 'Spell',
    'study.newWord': 'New word', 'study.beginQuiz': 'Start quiz', 'study.fallback': 'Not enough distinct choices. Spell the word instead.',
    'study.checkAnswer': 'Check', 'study.typePlaceholder': 'Type the word',
    'study.iKnow': 'I know this', 'study.masteredToast': 'Mastered — retired from reviews',
    'study.accuracy': 'accuracy',

    'me.account': 'Account', 'me.logout': 'Log out', 'me.theme': 'Theme', 'me.language': 'Language',
    'me.total': 'Total', 'me.learned': 'Learned', 'me.due': 'Due', 'me.mastered': 'Mastered',
    'me.accent': 'Pronunciation', 'me.us': 'US', 'me.uk': 'UK',
    'me.limits': 'Daily limits', 'me.dailyNew': 'New words / day', 'me.dailyReview': 'Reviews / day',
    'me.save': 'Save', 'me.settingsSaved': 'Saved',

    'err.session': 'Session expired, please log in again.',
    'err.network': 'Network error — is the server running?',
    'err.server': 'Server error, please try again later.',
    'err.generic': 'Request failed ({status}).',
    'err.tooMany': 'Too many attempts. Try again in {n}s.'
  },
  zh: {
    'app.title': '背单词',
    'nav.today': '今日', 'nav.study': '学习', 'nav.books': '单词本', 'nav.me': '我的',
    'today.hi': '欢迎回来，',
    'today.review': '复习 {n} 个词', 'today.allDone': '今日已清空 🎉',
    'today.start': '点击开始学习', 'today.addMore': '去单词本添加单词开始学习',
    'today.todo': '今日待复习 {n} 词', 'today.plan': '今日计划',
    'today.goal': '每日目标', 'today.goalUnit': '词/天', 'today.goalTitle': '设定每日新词上限',

    'common.cancel': '取消', 'common.save': '保存', 'common.delete': '删除',
    'common.add': '添加', 'common.edit': '编辑', 'common.back': '返回', 'common.done': '完成',

    'login.title': '背单词', 'login.subtitle': '基于记忆曲线的单词软件',
    'login.username': '用户名', 'login.password': '密码',
    'login.login': '登录', 'login.register': '注册账号',
    'login.toRegister': '没有账号？去注册', 'login.toLogin': '已有账号？去登录',
    'login.pwHint': '至少 6 位，且包含字母和数字。',

    'book.title': '单词本', 'book.new': '新建单词本', 'book.newName': '单词本名称',
    'book.editName': '重命名单词本', 'book.color': '颜色', 'book.addBtn': '＋ 添加', 'book.saveBtn': '✓ 保存',
    'book.none': '还没有单词本 —— 新建一个开始吧。',
    'book.words': '{n} 词', 'book.due': '{n} 待复习', 'book.allCaughtUp': '已复习完',
    'book.confirmDelete': '删除「{name}」及其所有单词？', 'book.deleted': '单词本已删除',
    'book.study': '学习', 'book.manage': '单词',
    'plan.title': '学习计划', 'plan.perDay': '每天词数', 'plan.total': '总词数', 'plan.days': '天数',
    'plan.remain': '共 {total} 词', 'plan.estimate': '约 {days} 天 · 预计 {date} 学完',
    'plan.doneAll': '这本已经全部学完啦', 'plan.save': '保存计划', 'plan.clear': '取消计划',
    'plan.saved': '计划已保存', 'plan.card': '每天 {n} · 约 {days} 天',

    'word.title': '单词', 'word.add': '添加单词', 'word.edit': '编辑单词',
    'word.term': '单词', 'word.phonetic': '音标', 'word.meaning': '释义',
    'word.example': '例句', 'word.tags': '标签', 'word.tagsPh': '如 n.、考试',
    'word.addBtn': '＋ 添加单词', 'word.saveBtn': '✓ 保存', 'word.none': '还没有单词。',
    'word.confirmDelete': '删除「{name}」？', 'word.saved': '单词已保存', 'word.deleted': '单词已删除',
    'word.lookup': '查词', 'word.lookupNotFound': '词典里没找到这个词',
    'word.loadMore': '显示更多（还有 {n}）',
    'word.backfill': '补全例句', 'word.backfilling': '补全中 {n}…',
    'word.backfillDone': '已补全 {n} 条例句', 'word.backfillNone': '没有缺例句的单词',
    'word.detail': '单词详情', 'word.forms': '词形变化', 'word.enDef': '英文释义',
    'word.due': '下次复习', 'word.reps': '复习次数',
    'word.memory': '记忆曲线', 'word.stage': '第 {n}/{total} 阶段', 'word.new': '待学（未学过）',
    'word.masteredBadge': '已掌握', 'word.markMastered': '✓ 标记已掌握', 'word.unmaster': '↩ 恢复复习',
    'word.mastered2': '已掌握', 'word.masteredHint': '已毕业，不再出现在复习里。',

    'study.title': '学习', 'study.remaining': '还剩 {n}', 'study.reveal': '显示答案',
    'study.again': '重来', 'study.hard': '困难', 'study.good': '良好', 'study.easy': '简单',
    'study.noDue': '暂时没有要复习的 🎉', 'study.done': '本轮学习完成 🎉',
    'study.pickBook': '选择一个单词本开始学习', 'study.allBooks': '全部单词本',
    'study.mistakes': '错题本', 'study.noMistakes': '错题本是空的，棒！🎉',
    'study.next': '下一题', 'study.score': '答对 {right}/{total}', 'study.again2': '再练一次',
    'study.more': '再来一组', 'study.noMore': '暂时没有更多单词了 🎉',
    'study.nextDays': '✓ {n} 天后再复习', 'study.relearn': '答错了 — 本轮稍后再练一次',
    'study.modeRecognize': '看词选义', 'study.modeReverse': '看义选词', 'study.modeSpell': '拼写',
    'study.newWord': '初次学习', 'study.beginQuiz': '开始答题', 'study.fallback': '有效选项不足，本题改为拼写。',
    'study.checkAnswer': '核对', 'study.typePlaceholder': '输入这个单词',
    'study.iKnow': '我已认识', 'study.masteredToast': '已掌握，退出复习',
    'study.accuracy': '正确率',

    'me.account': '账号', 'me.logout': '退出登录', 'me.theme': '主题', 'me.language': '语言',
    'me.total': '总词', 'me.learned': '已学', 'me.due': '待复习', 'me.mastered': '已掌握',
    'me.accent': '发音', 'me.us': '美音', 'me.uk': '英音',
    'me.limits': '每日上限', 'me.dailyNew': '每日新词', 'me.dailyReview': '每日复习',
    'me.save': '保存', 'me.settingsSaved': '已保存',

    'err.session': '登录已过期，请重新登录。',
    'err.network': '网络错误 —— 后端启动了吗？',
    'err.server': '服务器错误，请稍后再试。',
    'err.generic': '请求失败（{status}）。',
    'err.tooMany': '尝试过于频繁，请 {n} 秒后再试。'
  }
}

export function t(key, params) {
  const lang = localeState.lang
  let s = (dict[lang] && dict[lang][key]) || dict.en[key] || key
  if (params) {
    for (const k in params) s = s.replace(new RegExp('\\{' + k + '\\}', 'g'), params[k])
  }
  return s
}

export function localeDate(date, opts) {
  const d = date instanceof Date ? date : new Date(date + 'T00:00:00')
  const locale = localeState.lang === 'zh' ? 'zh-CN' : 'en-US'
  try { return d.toLocaleDateString(locale, opts) } catch (e) { return d.toISOString().slice(0, 10) }
}

const SERVER_MSG = [
  { m: 'Invalid username or password', k: () => (localeState.lang === 'zh' ? '用户名或密码错误' : 'Invalid username or password') },
  { m: 'Username already taken', k: () => (localeState.lang === 'zh' ? '用户名已被占用' : 'Username already taken') },
  { m: 'Username is required', k: () => (localeState.lang === 'zh' ? '请输入用户名' : 'Username is required') },
  { m: 'Password must be at least', k: () => t('login.pwHint') },
  { m: 'Word is required', k: () => (localeState.lang === 'zh' ? '请输入单词' : 'Word is required') },
  { m: 'Wordbook name is required', k: () => (localeState.lang === 'zh' ? '请输入单词本名称' : 'Wordbook name is required') }
]

export function localizeServerMessage(msg) {
  if (!msg) return null
  const secs = /(\d+)s/.exec(msg)
  if (msg.indexOf('Too many failed attempts') >= 0) return t('err.tooMany', { n: secs ? secs[1] : '?' })
  for (const e of SERVER_MSG) if (msg.indexOf(e.m) >= 0) return e.k()
  return msg
}

export const i18n = {
  install(app) {
    app.config.globalProperties.$t = t
  }
}
