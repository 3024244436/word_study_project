<template>
  <div class="wheel-wrap">
    <div class="wheel-window"></div>
    <div class="wheel" ref="wheel" @scroll="onScroll">
      <div
        v-for="(v, idx) in values"
        :key="v"
        class="wheel-item"
        :class="{ on: idx === centered }"
        :style="itemStyle(idx)"
        @click="pick(idx)"
      >{{ v }}</div>
    </div>
  </div>
</template>

<script>
const ITEM_H = 38

export default {
  name: 'WheelPicker',
  props: {
    modelValue: { type: Number, default: 1 },
    min: { type: Number, default: 1 },
    max: { type: Number, default: 100 },
    step: { type: Number, default: 1 }
  },
  emits: ['update:modelValue'],
  data() {
    return { centered: 0, pos: 0, itemH: ITEM_H }
  },
  computed: {
    values() {
      const out = []
      for (let v = this.min; v <= this.max; v += this.step) out.push(v)
      return out
    }
  },
  watch: {
    modelValue(v) {
      if (this.values[this.centered] !== v) this.scrollToValue(v, true)
    }
  },
  methods: {
    itemStyle(idx) {
      const dist = Math.abs(idx - this.pos)
      const scale = Math.max(0.68, 1 - dist * 0.16)
      const opacity = Math.max(0.22, 1 - dist * 0.32)
      return { transform: 'scale(' + scale.toFixed(3) + ')', opacity: opacity.toFixed(3) }
    },
    onScroll() {
      const el = this.$refs.wheel
      if (!el) return
      if (this._raf) return
      this._raf = requestAnimationFrame(() => {
        this._raf = null
        this.pos = el.scrollTop / this.itemH
        this.centered = Math.max(0, Math.min(Math.round(this.pos), this.values.length - 1))
      })
      clearTimeout(this._t)
      this._t = setTimeout(() => {
        const v = this.values[Math.max(0, Math.min(Math.round(el.scrollTop / this.itemH), this.values.length - 1))]
        if (v != null && v !== this.modelValue) this.$emit('update:modelValue', v)
      }, 110)
    },
    pick(idx) {
      this.scrollToValue(this.values[idx], true)
    },
    scrollToValue(v, smooth) {
      const i = this.values.indexOf(v)
      const idx = i < 0 ? 0 : i
      this.centered = idx
      this.pos = idx
      const el = this.$refs.wheel
      if (el && el.scrollTo) el.scrollTo({ top: idx * this.itemH, behavior: smooth ? 'smooth' : 'auto' })
    }
  },
  mounted() {
    this.$nextTick(() => this.scrollToValue(this.modelValue, false))
  }
}
</script>

<style scoped>
.wheel-wrap { position: relative; height: 190px; flex: 1; min-width: 0; }
.wheel-window {
  position: absolute; left: 6px; right: 6px; top: 76px; height: 38px;
  border-radius: 10px; background: var(--input); pointer-events: none; z-index: 0;
}
.wheel {
  position: relative; z-index: 1;
  height: 190px; overflow-y: auto; padding: 76px 0;
  scroll-snap-type: y mandatory;
  -ms-overflow-style: none; scrollbar-width: none;
  -webkit-mask-image: linear-gradient(180deg, transparent, #000 30%, #000 70%, transparent);
  mask-image: linear-gradient(180deg, transparent, #000 30%, #000 70%, transparent);
  overscroll-behavior: contain;
}
.wheel::-webkit-scrollbar { display: none; }
.wheel-item {
  height: 38px; display: flex; align-items: center; justify-content: center;
  scroll-snap-align: center; cursor: pointer;
  font-size: 24px; font-weight: 600; color: var(--muted);
  font-variant-numeric: tabular-nums;
  will-change: transform, opacity;
}
.wheel-item.on { color: var(--primary); font-weight: 700; }
@media (prefers-reduced-motion: reduce) { .wheel { scroll-behavior: auto; } }
</style>
