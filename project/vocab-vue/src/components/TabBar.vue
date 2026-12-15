<template>
  <nav class="tab-bar">
    <router-link
      v-for="tab in tabs"
      :key="tab.to"
      :to="tab.to"
      class="tab-link"
      :class="{ active: isActive(tab) }"
    >
      <span class="tab-ico">{{ tab.icon }}</span>
      <span>{{ $t(tab.labelKey) }}</span>
      <span v-if="tab.badge" class="tab-badge">{{ tab.badge }}</span>
    </router-link>
  </nav>
</template>

<script>
import { useWordbooksStore } from '../stores/wordbooks'

export default {
  name: 'TabBar',
  setup() {
    return { books: useWordbooksStore() }
  },
  computed: {
    tabs() {
      const due = this.books.totalDue
      return [
        { to: '/today', icon: '🏠', labelKey: 'nav.today', match: ['today'], badge: 0 },
        { to: '/study', icon: '🎯', labelKey: 'nav.study', match: ['study'], badge: due > 0 ? (due > 99 ? '99+' : due) : 0 },
        { to: '/books', icon: '📚', labelKey: 'nav.books', match: ['books', 'words', 'word'], badge: 0 },
        { to: '/me', icon: '👤', labelKey: 'nav.me', match: ['me'], badge: 0 }
      ]
    }
  },
  methods: {
    isActive(tab) { return tab.match.includes(this.$route.name) }
  }
}
</script>

<style scoped>
.tab-link {
  position: relative;
  flex: 1; text-decoration: none; cursor: pointer;
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 3px;
  color: var(--muted); font-size: 11px; font-weight: 600; transition: color .15s;
}
.tab-link.active { color: var(--primary); }
.tab-ico { font-size: 21px; line-height: 1; }
.tab-badge {
  position: absolute; top: 4px; left: 50%; margin-left: 6px;
  min-width: 16px; height: 16px; padding: 0 4px; border-radius: 999px;
  background: var(--expense); color: #fff; font-size: 10px; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
}
</style>
