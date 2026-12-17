import { it, expect, vi, afterEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import StudyView from '../views/StudyView.vue'
import api from '../api'

vi.mock('../speak', () => ({ speakWord: vi.fn() }))
const card = { id: 41, term: 'orbit', phonetic: '/orbit/', meaning: '轨道',
  options: ['轨道', '太阳', '地球', '月亮'], termOptions: ['orbit', 'sun', 'earth', 'moon'] }
let view
async function openQuiz(mode, changes) {
  setActivePinia(createPinia())
  localStorage.setItem('vocab-quiz-mode', mode)
  vi.spyOn(api, 'listWordbooks').mockResolvedValue([])
  vi.spyOn(api, 'quiz').mockResolvedValue([{ ...card, ...changes }])
  vi.spyOn(api, 'grade').mockResolvedValue({ intervalDays: 0 })
  view = mount(StudyView, { global: { mocks: { $t: key => key, $route: { query: {} } } } })
  await flushPromises()
}
afterEach(() => {
  view?.unmount()
  vi.restoreAllMocks()
  localStorage.clear()
})

it.each(['recognize', 'reverse', 'spell'])('shows a new word once before %s and skips preview on retry', async mode => {
  await openQuiz(mode, { fresh: true })
  expect(view.get('.preview').text()).toContain('轨道')
  expect(view.text()).toContain('orbit')
  expect(view.text()).toContain('/orbit/')
  expect(view.find('.option, .spell-input').exists()).toBe(false)
  expect(api.grade).not.toHaveBeenCalled()
  await view.get('.start-quiz').trigger('click')
  expect(api.grade).not.toHaveBeenCalled()
  if (mode === 'spell') {
    await view.get('input').setValue('wrong')
    await view.get('input').trigger('keyup.enter')
  } else {
    await view.findAll('.option')[1].trigger('click')
  }
  expect(api.grade).toHaveBeenCalledExactlyOnceWith(41, 'again')
  await view.get('.next').trigger('click')
  expect(view.find('.preview').exists()).toBe(false)
  expect(view.find('.option, .spell-input').exists()).toBe(true)
})

for (const mode of ['recognize', 'reverse']) {
  const key = mode === 'reverse' ? 'termOptions' : 'options'
  it.each([1, 2, 3, 4])('%s candidates in ' + mode, async count => {
    await openQuiz(mode, { [key]: card[key].slice(0, count) })
    if (count === 4) {
      expect(view.findAll('.option')).toHaveLength(4)
      expect(view.find('input').exists()).toBe(false)
      return
    }
    expect(view.find('.option').exists()).toBe(false)
    expect(view.text()).not.toContain('orbit')
    expect(localStorage.getItem('vocab-quiz-mode')).toBe(mode)
    await view.get('input').setValue(' ORBIT ')
    await view.get('input').trigger('keyup.enter')
    await view.get('input').trigger('keyup.enter')
    expect(api.grade).toHaveBeenCalledExactlyOnceWith(41, 'good')
  })
}
it('rejects visually duplicate meanings', async () => {
  await openQuiz('recognize', { options: ['轨道', '太阳', '天体；星球；甲', '天体；星球；乙'] })
  expect(view.find('.spell-input').exists()).toBe(true)
})
