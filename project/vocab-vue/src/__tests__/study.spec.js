import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import api from '../api'
import { setLang, localeState, localizeServerMessage } from '../i18n'
import StudyView from '../views/StudyView.vue'

describe('StudyView & i18n behavior (TDD Red)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    vi.restoreAllMocks()
  })

  it('setLang updates localeState and localizeServerMessage translates known server errors', () => {
    setLang('zh')
    expect(localeState.lang).toBe('zh')
    expect(localizeServerMessage('Invalid username or password')).toContain('用户名')
  })

  it('loads quiz questions and submits grade on answer choice', async () => {
    vi.spyOn(api, 'quiz').mockResolvedValue([
      {
        id: 101,
        term: 'inspect',
        phonetic: '/ɪnˈspekt/',
        meaning: 'vt. 检查；视察；审查',
        options: ['vt. 检查；视察；审查', 'n. 观众', 'vt. 拒绝', 'v. 运输'],
        termOptions: ['inspect', 'spectator', 'reject', 'transport'],
        example: 'Inspect the site.',
        fresh: true
      }
    ])
    const gradeSpy = vi.spyOn(api, 'grade').mockResolvedValue({ id: 101, intervalDays: 1 })

    const wrapper = mount(StudyView, {
      global: {
        mocks: {
          $t: (k) => k,
          $route: { query: {} },
          $router: { push: vi.fn() }
        }
      }
    })
    await flushPromises()

    expect(wrapper.vm.questions).toHaveLength(1)
    expect(wrapper.vm.shortMeaning('vt. 检查；视察；审查')).toBe('vt. 检查；视察')

    wrapper.vm.choose('vt. 检查；视察；审查')
    expect(gradeSpy).toHaveBeenCalledWith(101, 'good')
  })

  it('marks current word as mastered when iKnow is triggered', async () => {
    vi.spyOn(api, 'quiz').mockResolvedValue([
      {
        id: 202,
        term: 'predict',
        meaning: '预言',
        options: ['预言', '拒绝'],
        termOptions: ['predict', 'reject'],
        fresh: false
      }
    ])
    const masterSpy = vi.spyOn(api, 'master').mockResolvedValue({ id: 202, mastered: 1 })

    const wrapper = mount(StudyView, {
      global: {
        mocks: {
          $t: (k) => k,
          $route: { query: {} },
          $router: { push: vi.fn() }
        }
      }
    })
    await flushPromises()

    await wrapper.vm.iKnow()
    expect(masterSpy).toHaveBeenCalledWith(202)
  })
})
