// 复制到 vocab-vue/src/__tests__ 后单独运行，输出进入答题页时可点击的选项数。
import { expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import api from '../api'
import StudyView from '../views/StudyView.vue'

it.each([[true, 4], [false, 4], [false, 1]])(
  'fresh=%s, candidates=%i',
  async (fresh, count) => {
    setActivePinia(createPinia())
    localStorage.clear()
    const options = ['轨道', '地球', '太阳', '月亮'].slice(0, count)
    vi.spyOn(api, 'quiz').mockResolvedValue([
      { id: 1, term: 'orbit', meaning: '轨道', options, fresh }
    ])
    const grade = vi.spyOn(api, 'grade').mockResolvedValue({ intervalDays: 1 })
    const view = mount(StudyView, {
      global: { mocks: { $t: k => k, $route: { query: {} }, $router: { push: vi.fn() } } }
    })
    try {
      await flushPromises()
      const buttons = view.findAll('button.option:not(:disabled)')
      if (buttons.length) await buttons[0].trigger('click')
      console.log(JSON.stringify({ fresh, count, enabled: buttons.length, grades: grade.mock.calls.length }))
      // 首学先展示学习卡。非首学的四选一题应有四个可选项。
      expect(buttons.length).toBe(fresh ? 0 : 4)
      if (fresh) expect(grade).not.toHaveBeenCalled()
    } finally {
      view.unmount()
      vi.restoreAllMocks()
    }
  }
)
