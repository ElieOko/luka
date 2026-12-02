<script setup lang="ts">
import { computed } from 'vue'
import { coverage, initials, isCovered, type StackedChain, type VcPerson } from '@/domain/valuechain/model'

const props = defineProps<{
  chains: StackedChain[]
  people: Record<string, VcPerson>
  selectedId: string
  threshold?: number
}>()

const emit = defineEmits<{
  select: [id: string]
  'link-click': [payload: { chainId: string; linkId: string }]
  add: []
}>()

const W = 680
const H = 400
const CX = 340
const CY = 200
const CW = 132
const CH = 34

const selected = computed(() => props.chains.find((c) => c.id === props.selectedId) ?? props.chains[0])
const coverageValue = computed(() => coverage(props.chains))
const percent = computed(() => Math.round(coverageValue.value * 100))
const threshold = computed(() => props.threshold ?? 0.6)
const hatched = computed(() => coverageValue.value >= threshold.value)
const amp = computed(() => (coverageValue.value > 0.3 && !hatched.value ? coverageValue.value ** 2 * 7 : 0))
const crack = computed(() => (hatched.value ? 0 : Math.min(1, Math.max(0, (coverageValue.value - 0.45) / 0.35))))

const points = computed(() =>
  (selected.value?.links ?? []).map((link, i, all) => {
    const a = -Math.PI / 2 + (2 * Math.PI * i) / all.length
    return {
      link,
      person: link.personId ? props.people[link.personId] : null,
      x: CX + ((W - CW) / 2) * Math.cos(a),
      y: CY + ((H - CH) / 2) * Math.sin(a),
    }
  }),
)

const done = (c: StackedChain) => c.links.filter(isCovered).length

function click(link: { id: string }) {
  emit('link-click', { chainId: selected.value!.id, linkId: link.id })
}
</script>

<template>
  <section class="kegg" :style="{ '--amp': amp }">
    <svg :viewBox="`0 0 ${W} ${H}`" role="img" aria-label="Œuf d'activité entouré des maillons de la chaîne de valeur">
      <line
        v-for="p in points"
        :key="p.link.id"
        :x1="CX"
        :y1="CY"
        :x2="p.x"
        :y2="p.y"
        class="rail"
        :class="{ on: isCovered(p.link) }"
        :stroke-width="isCovered(p.link) ? 2 + coverageValue * 4 : 1.5"
      />

      <g class="egg" :class="{ shake: amp > 0 }">
        <circle class="orb" :class="{ open: hatched }" cx="340" cy="245" r="20" />
        <path
          class="shell"
          d="M271 215 L300 228 L322 211 L345 230 L365 210 L385 228 L409 215 C410 262 380 290 340 290 C300 290 270 262 271 215 Z"
        />
        <g class="top" :class="{ open: hatched }">
          <path
            class="shell"
            d="M271 215 C271 180 290 120 340 120 C390 120 409 180 409 215 L385 228 L365 210 L345 230 L322 211 L300 228 Z"
          />
        </g>
        <path
          class="crack"
          :style="{ opacity: crack }"
          d="M300 228 l-10 12 l6 14 M385 228 l12 14 M322 211 l-8 -26 l12 -14 M365 210 l10 -30 l-8 -14"
        />
      </g>

      <g
        v-for="p in points"
        :key="p.link.id"
        class="chip"
        :class="{ on: isCovered(p.link) }"
        role="button"
        tabindex="0"
        :aria-label="p.link.label"
        :transform="`translate(${p.x - CW / 2} ${p.y - CH / 2})`"
        @click="click(p.link)"
        @keydown.enter.prevent="click(p.link)"
        @keydown.space.prevent="click(p.link)"
      >
        <rect :width="CW" :height="CH" :rx="CH / 2" />
        <text :x="CW / 2" :y="CH / 2 + 4">{{ isCovered(p.link) ? '' : '+ ' }}{{ p.link.label }}</text>
        <g v-if="isCovered(p.link) && p.person" class="badge">
          <circle :cx="CW - 8" cy="-2" r="12" />
          <text :x="CW - 8" y="2">{{ initials(p.person.name) }}</text>
        </g>
      </g>
    </svg>

    <p class="pct">Chaîne de valeur couverte : <strong>{{ percent }} %</strong></p>
    <div class="track">
      <div class="fill" :style="{ width: percent + '%' }" />
      <i :style="{ left: threshold * 100 + '%' }" />
    </div>

    <ul class="stack">
      <li v-for="c in chains" :key="c.id">
        <button type="button" :class="{ sel: c.id === selected?.id }" @click="emit('select', c.id)">
          <span>{{ c.name }}</span>
          <progress :value="done(c)" :max="c.links.length" />
          <small>{{ done(c) }}/{{ c.links.length }}</small>
        </button>
      </li>
    </ul>
    <button type="button" class="add" @click="emit('add')">Ajouter une chaîne</button>
  </section>
</template>

<style scoped>
.kegg {
  max-width: 100%;
  color: var(--k-ink);
}
svg {
  width: 100%;
  display: block;
  overflow: visible;
}
.rail {
  stroke: var(--k-rose);
  stroke-dasharray: 4 5;
  stroke-linecap: round;
}
.rail.on {
  stroke: var(--k-bright);
  stroke-dasharray: none;
}

.shell {
  fill: var(--k-bright);
  stroke: var(--k-deep);
  stroke-width: 2;
  stroke-linejoin: round;
}
.crack {
  fill: none;
  stroke: #fff;
  stroke-width: 2;
  stroke-linecap: round;
  opacity: 0;
}
.orb {
  fill: var(--k-blush);
  stroke: var(--k-deep);
  stroke-width: 2;
  transform-origin: 340px 245px;
  transition: transform 0.9s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.orb.open {
  transform: translateY(-85px) scale(2.2);
}
.top {
  transform-origin: 340px 215px;
  transition: transform 0.9s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.top.open {
  transform: translate(-75px, -55px) rotate(-40deg);
}
.egg.shake {
  transform-origin: 340px 290px;
  animation: wobble 0.35s ease-in-out infinite alternate;
}
@keyframes wobble {
  from {
    transform: rotate(calc(var(--amp) * -1deg));
  }
  to {
    transform: rotate(calc(var(--amp) * 1deg));
  }
}

.chip {
  cursor: pointer;
  outline: none;
}
.chip rect {
  fill: #fff;
  stroke: var(--k-rose);
  stroke-width: 1.5;
  stroke-dasharray: 6 5;
}
.chip text {
  fill: var(--k-deep);
  font: 500 12px system-ui, sans-serif;
  text-anchor: middle;
}
.chip.on rect {
  fill: var(--k-deep);
  stroke: var(--k-deep);
  stroke-dasharray: none;
}
.chip.on text {
  fill: #fff;
}
.chip .badge circle {
  fill: var(--k-blush);
  stroke: var(--k-deep);
  stroke-width: 1.5;
}
.chip .badge text {
  fill: var(--k-ink);
  font-size: 10px;
}
.chip:focus-visible rect {
  stroke: var(--k-ink);
  stroke-width: 2.5;
}

.pct {
  margin: 8px 0 6px;
}
.track {
  position: relative;
  height: 8px;
  background: var(--k-blush);
  border-radius: 4px;
}
.fill {
  height: 100%;
  background: var(--k-bright);
  border-radius: 4px;
  transition: width 0.4s ease;
}
.track i {
  position: absolute;
  top: -4px;
  width: 2px;
  height: 16px;
  background: var(--k-ink);
}

.stack {
  list-style: none;
  padding: 0;
  margin: 16px 0 8px;
  display: grid;
  gap: 8px;
}
.stack button {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  cursor: pointer;
  background: transparent;
  border: 1px solid var(--k-rose);
  border-radius: 12px;
  color: inherit;
  font: inherit;
}
.stack button.sel {
  background: var(--k-blush);
  border: 2px solid var(--k-bright);
  padding: 11px;
}
.stack span {
  flex: 1;
  text-align: left;
  font-weight: 500;
}
progress {
  width: 80px;
  height: 6px;
  accent-color: var(--k-bright);
}
.add {
  padding: 8px 14px;
  border: 1px solid var(--k-deep);
  border-radius: 8px;
  background: transparent;
  color: var(--k-deep);
  font: inherit;
  cursor: pointer;
}

@media (prefers-reduced-motion: reduce) {
  .egg.shake {
    animation: none;
  }
  .orb,
  .top,
  .fill {
    transition: none;
  }
}
</style>