import axios from 'axios'

export const http = axios.create({ baseURL: '/api' })

export function setUnauthorizedHandler(fn) {
  throw new Error('TDD Red: setUnauthorizedHandler not implemented')
}

function unimplemented(name) {
  return () => Promise.reject(new Error(`TDD Red: api.${name} not implemented`))
}

export default {
  register: unimplemented('register'),
  login: unimplemented('login'),
  me: unimplemented('me'),

  listWordbooks: unimplemented('listWordbooks'),
  createWordbook: unimplemented('createWordbook'),
  updateWordbook: unimplemented('updateWordbook'),
  deleteWordbook: unimplemented('deleteWordbook'),
  createPreset: unimplemented('createPreset'),

  lookup: unimplemented('lookup'),
  example: unimplemented('example'),

  listRoots: unimplemented('listRoots'),
  getRoot: unimplemented('getRoot'),
  listAffixes: unimplemented('listAffixes'),
  getAffix: unimplemented('getAffix'),

  stats: unimplemented('stats'),
  getSettings: unimplemented('getSettings'),
  saveSettings: unimplemented('saveSettings'),

  listWords: unimplemented('listWords'),
  getWord: unimplemented('getWord'),
  createWord: unimplemented('createWord'),
  createWords: unimplemented('createWords'),
  updateWord: unimplemented('updateWord'),
  deleteWord: unimplemented('deleteWord'),
  backfillExamples: unimplemented('backfillExamples'),

  due: unimplemented('due'),
  quiz: unimplemented('quiz'),
  grade: unimplemented('grade'),
  master: unimplemented('master'),
  unmaster: unimplemented('unmaster')
}
