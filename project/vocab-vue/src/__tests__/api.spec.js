import { describe, it, expect, vi, beforeEach } from 'vitest'
import api, { http, setUnauthorizedHandler } from '../api'

describe('api client & interceptors (TDD Green)', () => {
  beforeEach(() => {
    localStorage.clear()
    setUnauthorizedHandler(() => {})
  })

  it('attaches Authorization Bearer token from localStorage on requests', async () => {
    localStorage.setItem('vocab-token', 'jwt-abc-123')
    const adapter = vi.fn(async (config) => ({
      data: [],
      status: 200,
      statusText: 'OK',
      headers: {},
      config
    }))
    http.defaults.adapter = adapter

    await api.listWordbooks()

    expect(adapter).toHaveBeenCalledTimes(1)
    expect(adapter.mock.calls[0][0].headers.Authorization).toBe('Bearer jwt-abc-123')
  })

  it('invokes unauthorized handler on 401 for non-auth endpoints', async () => {
    const onUnauthorized = vi.fn()
    setUnauthorizedHandler(onUnauthorized)
    http.defaults.adapter = async (config) => {
      const err = new Error('Unauthorized')
      err.config = config
      err.response = { status: 401, data: { message: 'Not authenticated' } }
      throw err
    }

    await expect(api.getSettings()).rejects.toThrow()
    expect(onUnauthorized).toHaveBeenCalledTimes(1)
  })

  it('does not invoke unauthorized handler on 401 for /auth/login', async () => {
    const onUnauthorized = vi.fn()
    setUnauthorizedHandler(onUnauthorized)
    http.defaults.adapter = async (config) => {
      const err = new Error('Unauthorized')
      err.config = config
      err.response = { status: 401, data: { message: 'Invalid username or password' } }
      throw err
    }

    await expect(api.login('alice', 'wrong')).rejects.toThrow()
    expect(onUnauthorized).not.toHaveBeenCalled()
  })

  it('calls correct REST endpoints for review quiz, grade, master, and settings', async () => {
    const calls = []
    http.defaults.adapter = async (config) => {
      calls.push({ method: config.method, url: config.url, params: config.params })
      return { data: {}, status: 200, statusText: 'OK', headers: {}, config }
    }

    await api.quiz({ wordbookId: 3, wrong: true })
    await api.grade(15, 'good')
    await api.master(15)
    await api.saveSettings({ dailyNewLimit: 30, dailyReviewLimit: 150 })

    expect(calls[0]).toMatchObject({ method: 'get', url: '/review/quiz', params: { wordbookId: 3, wrong: true } })
    expect(calls[1]).toMatchObject({ method: 'post', url: '/review/15', params: { grade: 'good' } })
    expect(calls[2]).toMatchObject({ method: 'post', url: '/review/15/master' })
    expect(calls[3]).toMatchObject({ method: 'put', url: '/settings' })
  })
})
