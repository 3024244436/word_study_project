<template>
  <div class="study-page">
    <!-- TDD Red Stub: quiz UI, learn card, options, and mastery action not implemented -->
  </div>
</template>
<script>
export default {
  name: 'StudyView',
  data() {
    return {
      questions: [],
      i: 0,
      mode: 'recognize',
      answered: false
    }
  },
  methods: {
    shortMeaning() {
      throw new Error('TDD Red: StudyView.shortMeaning not implemented')
    },
    choose() {
      throw new Error('TDD Red: StudyView.choose not implemented')
    },
    iKnow() {
      throw new Error('TDD Red: StudyView.iKnow not implemented')
    }
  }
}
</script>
