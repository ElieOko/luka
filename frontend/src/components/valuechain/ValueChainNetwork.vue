<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { SHAPES, type ShapeKey } from '@/domain/valuechain/layouts'
import { relationKey, initials, type VcPerson } from '@/domain/valuechain/model'

const props = defineProps<{
  people: VcPerson[]
  roles: Record<string, string>
  relations: Set<string>
  recommended: Set<string>
  shape: ShapeKey
  selectedId?: string | null
  expanded?: boolean
}>()

const emit = defineEmits<{
  select: [id: string]
  toggle: [key: string]
}>()

const W = 680
const H = computed(() => (props.expanded ? 340 : 260))

const layout = computed(() => SHAPES[props.shape])

const time = ref(0)
const display = ref<{ x: number; y: number }[]>([])

let raf = 0
function tick(ts: number) {
  time.value = ts / 1000
  const n = props.people.length
  if (!n) {
    raf = requestAnimationFrame(tick)
    return
  }
  const targets = props.people.map((_, i) => layout.value.position(i, n, W, H.value, time.value))
  if (display.value.length !== n) {
    display.value = targets.map((t) => ({ ...t }))
  } else {
    display.value = display.value.map((p, i) => ({
      x: p.x + (targets[i]!.x - p.x) * 0.14,
      y: p.y + (targets[i]!.y - p.y) * 0.14,
    }))
  }
  raf = requestAnimationFrame(tick)
}

onMounted(() => {
  raf = requestAnimationFrame(tick)
})
onUnmounted(() => cancelAnimationFrame(raf))

watch(
  () => [props.shape, props.people.length],
  () => {
    display.value = []
  },
)

const hubY = computed(() => H.value * 0.47)
const CX = W / 2

const points = computed(() =>
  display.value.map((p, i) => ({
    person: props.people[i]!,
    x: p.x,
    y: p.y,
  })),
)

const pairs = computed(() => {
  const out: { i: number; j: number }[] = []
  for (let i = 0; i < props.people.length; i++)
    for (let j = i + 1; j < props.people.length; j++) out.push({ i, j })
  return out
})

function lineClass(i: number, j: number) {
  const key = relationKey(props.people[i]!.id, props.people[j]!.id)
  if (props.relations.has(key)) return 'solid'
  if (props.recommended.has(key)) return 'dash'
  return ''
}

function onSvgClick(ev: MouseEvent) {
  const svg = ev.currentTarget as SVGSVGElement
  const pt = svg.createSVGPoint()
  pt.x = ev.clientX
  pt.y = ev.clientY
  const ctm = svg.getScreenCTM()
  if (!ctm) return
  const loc = pt.matrixTransform(ctm.inverse())

  const hit = points.value.findIndex((p) => Math.hypot(p.x - loc.x, p.y - loc.y) < 28)
  if (hit >= 0) {
    emit('select', props.people[hit]!.id)
    return
  }

  pairs.value.some(({ i, j }) => {
    const key = relationKey(props.people[i]!.id, props.people[j]!.id)
    if (!props.relations.has(key) && !props.recommended.has(key)) return false
    const a = points.value[i]!
    const b = points.value[j]!
    if (distToSegment(loc.x, loc.y, a.x, a.y, b.x, b.y) < 14) {
      emit('toggle', key)
      return true
    }
    return false
  })
}

function distToSegment(px: number, py: number, ax: number, ay: number, bx: number, by: number) {
  const abx = bx - ax
  const aby = by - ay
  const len2 = abx * abx + aby * aby
  const t = len2 === 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * abx + (py - ay) * aby) / len2))
  return Math.hypot(px - ax - t * abx, py - ay - t * aby)
}
</script>

<template>
  <svg
    class="net"
    :class="{ expanded: !!expanded }"
    :viewBox="`0 0 ${W} ${H}`"
    role="img"
    aria-label="Réseau des profils de la chaîne"
    @click="onSvgClick"
  >
    <template v-if="layout.hub">
      <line
        v-for="(p, idx) in points"
        :key="`hub-${idx}`"
        :x1="CX"
        :y1="hubY"
        :x2="p.x"
        :y2="p.y"
        class="hub"
      />
      <circle :cx="CX" :cy="hubY" r="24" class="hub-core" />
      <text :x="CX" :y="hubY + 4" class="hub-label">Activité</text>
    </template>

    <line
      v-for="{ i, j } in pairs"
      :key="`${i}-${j}`"
      v-show="lineClass(i, j)"
      :class="['link', lineClass(i, j)]"
      :x1="points[i]?.x"
      :y1="points[i]?.y"
      :x2="points[j]?.x"
      :y2="points[j]?.y"
    />

    <g v-for="p in points" :key="p.person.id" class="node" :class="{ sel: p.person.id === selectedId }">
      <circle :cx="p.x" :cy="p.y" r="26" />
      <text :x="p.x" :y="p.y + 5" class="ini">{{ initials(p.person.name) }}</text>
      <text :x="p.x" :y="p.y + 44" class="role">{{ roles[p.person.id] ?? '' }}</text>
    </g>
  </svg>
</template>

<style scoped>
.net {
  width: 100%;
  display: block;
  background: transparent;
  cursor: pointer;
  min-height: 200px;
}
.net.expanded {
  min-height: 280px;
}
.hub {
  stroke: var(--k-bright);
  stroke-width: 1.5;
  stroke-dasharray: 8 12;
  opacity: 0.45;
}
.hub-core {
  fill: var(--k-bright);
  stroke: var(--k-deep);
  stroke-width: 2;
}
.hub-label {
  fill: #fff;
  font: 500 11px system-ui, sans-serif;
  text-anchor: middle;
}
.link.solid {
  stroke: var(--k-bright);
  stroke-width: 3;
  stroke-linecap: round;
}
.link.dash {
  stroke: var(--k-bright);
  stroke-width: 2;
  stroke-linecap: round;
  stroke-dasharray: 14 16;
  opacity: 0.55;
}
.node circle {
  fill: var(--k-blush);
  stroke: var(--k-deep);
  stroke-width: 2;
  transition: fill 0.2s ease;
}
.node.sel circle {
  fill: var(--k-deep);
  stroke-width: 3;
}
.ini {
  fill: var(--k-ink);
  font: 600 13px system-ui, sans-serif;
  text-anchor: middle;
}
.node.sel .ini {
  fill: #fff;
}
.role {
  fill: var(--k-ink-soft);
  font: 500 11px system-ui, sans-serif;
  text-anchor: middle;
}
</style>