import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import api from '../api'
import { setLang, localeState, localizeServerMessage } from '../i18n'
import StudyView from '../views/StudyView.vue'

describe('StudyView & i18n behavior (TDD Green)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    vi.restoreAllMocks()
  })

  it('setLang updates localeState and localizeServerMessage translates known server errors', () => {
    setLang('zh')
    expect(localeState.lang).toBe('zh')
    expect(localizeServerMessage('Invalid username or password')).toContain('用户名')
    expect(localizeServerMessage('Too many failed attempts. Try again in 120s.')).toContain('120')
  })

  it('loads quiz questions and submits grade good on correct answer choice', async () => {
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

    await wrapper.get('.start-quiz').trigger('click')
    wrapper.vm.choose('vt. 检查；视察；审查')
    expect(gradeSpy).toHaveBeenCalledWith(101, 'good')
    expect(wrapper.vm.right).toBe(1)
  })

  it('submits grade again and appends relearn entry on wrong answer', async () => {
    vi.spyOn(api, 'quiz').mockResolvedValue([
      {
        id: 102,
        term: 'reject',
        meaning: '拒绝',
        options: ['拒绝', '接受', '检查', '运输'],
        termOptions: ['reject', 'accept'],
        fresh: false
      }
    ])
    const gradeSpy = vi.spyOn(api, 'grade').mockResolvedValue({ id: 102, intervalDays: 0 })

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

    wrapper.vm.choose('接受')
    expect(gradeSpy).toHaveBeenCalledWith(102, 'again')
    expect(wrapper.vm.questions).toHaveLength(2)
    expect(wrapper.vm.questions[1]._relearn).toBe(true)
  })

  it('validates spell mode case-insensitively and marks mastered on iKnow', async () => {
    vi.spyOn(api, 'quiz').mockResolvedValue([
      {
        id: 202,
        term: 'Predict',
        meaning: '预言',
        options: ['预言', '拒绝'],
        termOptions: ['Predict', 'reject'],
        fresh: false
      },
      {
        id: 203,
        term: 'export',
        meaning: '出口',
        options: ['出口', '进口'],
        termOptions: ['export', 'import'],
        fresh: false
      }
    ])
    const gradeSpy = vi.spyOn(api, 'grade').mockResolvedValue({ id: 202, intervalDays: 1 })
    const masterSpy = vi.spyOn(api, 'master').mockResolvedValue({ id: 203, mastered: 1 })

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

    wrapper.vm.mode = 'spell'
    wrapper.vm.typed = '  predict '
    wrapper.vm.checkSpell()
    expect(gradeSpy).toHaveBeenCalledWith(202, 'good')

    wrapper.vm.next()
    await wrapper.vm.iKnow()
    expect(masterSpy).toHaveBeenCalledWith(203)
  })
})
