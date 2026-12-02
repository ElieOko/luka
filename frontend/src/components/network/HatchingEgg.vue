<script setup lang="ts">
import { computed } from 'vue'
import type { EggTone, NetworkNode } from '@/domain/valueChain'
import { firstNameOf, isHatchable } from '@/domain/valueChain'

const props = defineProps<{
  node: NetworkNode
  hatched: boolean
}>()

const emit = defineEmits<{
  select: []
}>()

const palettes: Record<EggTone, { a: string; b: string; c: string; speckle: string }> = {
  CREAM: { a: '#fff8ee', b: '#f0d0ae', c: '#c98a58', speckle: '#a45d32' },
  BLUSH: { a: '#ffe9e6', b: '#f3b3ad', c: '#c45c5a', speckle: '#8e2f36' },
  GOLD: { a: '#fff6d6', b: '#e8b86d', c: '#b57a2a', speckle: '#7a4a12' },
  WINE: { a: '#f8dce0', b: '#c45c68', c: '#7a1020', speckle: '#3d0710' },
  IVORY: { a: '#fffdf8', b: '#eadfcb', c: '#c4b496', speckle: '#8a7760' },
  SPECKLED: { a: '#faead8', b: '#ddb892', c: '#a56b48', speckle: '#5c3317' },
}

const palette = computed(() => palettes[props.node.eggTone])
const gid = computed(() => `egg-${props.node.id}`)
const clipTop = computed(() => (props.hatched ? `egg-top-${props.node.id}` : `egg-top-s-${props.node.id}`))
const clipBot = computed(() => (props.hatched ? `egg-bot-${props.node.id}` : `egg-bot-s-${props.node.id}`))
const ready = computed(() => isHatchable(props.node))
const initial = computed(() => firstNameOf(props.node.displayName).slice(0, 1).toUpperCase())
const label = computed(() =>
  ready.value
    ? `Œuf de ${props.node.displayName}, prêt à éclore`
    : `Œuf de ${props.node.displayName}, profil à ${props.node.completenessPercent} %`,
)

const body =
  'M40 9 C57 11 71 26 72 50 C73 74 58 93 40 93 C22 93 7 74 8 50 C9 26 23 11 40 9Z'
const crackEdge = 'M8 51 L18 46 L27 56 L36 45 L40 53 L46 44 L55 57 L64 47 L72 51'
</script>

<template>
  <button
    class="egg"
    type="button"
    :class="{ ready, hatched, incubating: !ready }"
    :aria-label="label"
    @click="emit('select')"
  >
    <svg viewBox="0 0 80 100" aria-hidden="true">
      <defs>
        <radialGradient :id="gid" cx="36%" cy="30%" r="70%">
          <stop offset="0%" :stop-color="palette.a" />
          <stop offset="48%" :stop-color="palette.b" />
          <stop offset="100%" :stop-color="palette.c" />
        </radialGradient>
        <clipPath :id="`egg-top-s-${node.id}`">
          <rect x="0" y="0" width="80" height="51" />
        </clipPath>
        <clipPath :id="`egg-bot-s-${node.id}`">
          <rect x="0" y="51" width="80" height="49" />
        </clipPath>
        <clipPath :id="`egg-top-${node.id}`">
          <path d="M0 0 H80 V51 L72 51 L64 47 L55 57 L46 44 L40 53 L36 45 L27 56 L18 46 L8 51 L0 51 Z" />
        </clipPath>
        <clipPath :id="`egg-bot-${node.id}`">
          <path d="M0 51 L8 51 L18 46 L27 56 L36 45 L40 53 L46 44 L55 57 L64 47 L72 51 L80 51 V100 H0 Z" />
        </clipPath>
      </defs>
      <ellipse class="shadow" cx="40" cy="94" rx="16" ry="3.5" />
      <g class="halo" v-if="ready && !hatched">
        <ellipse cx="40" cy="52" rx="30" ry="38" />
      </g>
      <g class="shell top">
        <g :clip-path="`url(#${clipTop})`">
          <path :d="body" :fill="`url(#${gid})`" />
          <path class="shine" d="M26 20 C34 12 50 14 52 26 C46 24 32 26 26 20Z" />
          <circle class="dot" cx="30" cy="32" r="1.5" :fill="palette.speckle" />
          <circle class="dot" cx="48" cy="28" r="1.2" :fill="palette.speckle" />
          <circle class="dot" cx="41" cy="38" r="1.7" :fill="palette.speckle" />
          <circle class="dot" cx="24" cy="42" r="1.1" :fill="palette.speckle" />
        </g>
      </g>
      <g class="shell bottom">
        <g :clip-path="`url(#${clipBot})`">
          <path :d="body" :fill="`url(#${gid})`" />
          <circle class="dot" cx="28" cy="68" r="1.6" :fill="palette.speckle" />
          <circle class="dot" cx="50" cy="72" r="1.3" :fill="palette.speckle" />
          <circle class="dot" cx="39" cy="80" r="1.5" :fill="palette.speckle" />
        </g>
      </g>
      <path class="seam" :d="crackEdge" />
      <g class="yolk">
        <circle cx="40" cy="54" r="15" />
        <text x="40" y="59" text-anchor="middle">{{ initial }}</text>
      </g>
    </svg>
    <span class="pct">{{ node.completenessPercent }}%</span>
  </button>
</template>

<style scoped>
.egg {
  position: relative;
  width: 84px;
  height: 108px;
  padding: 0;
  border: 0;
  background: transparent;
  animation: bob 3.2s ease-in-out infinite;
}
.shadow {
  fill: rgba(0, 0, 0, 0.28);
}
.halo ellipse {
  fill: none;
  stroke: #e8b86d;
  stroke-width: 1.3;
  opacity: 0.55;
  animation: pulse-ring 2.4s ease-out infinite;
}
.shell {
  transform-origin: 40px 52px;
  transition: transform 0.7s cubic-bezier(0.22, 1, 0.36, 1);
}
.shine {
  fill: rgba(255, 255, 255, 0.5);
}
.dot {
  opacity: 0.38;
}
.seam {
  fill: none;
  stroke: #5c2218;
  stroke-width: 1.5;
  stroke-linecap: round;
  stroke-linejoin: round;
  stroke-dasharray: 90;
  stroke-dashoffset: 90;
  opacity: 0;
}
.yolk {
  opacity: 0;
  transform: scale(0.35);
  transform-origin: 40px 54px;
  transition: opacity 0.4s 0.15s, transform 0.55s cubic-bezier(0.22, 1, 0.36, 1) 0.12s;
}
.yolk circle {
  fill: #fff6ea;
  stroke: #e8b86d;
  stroke-width: 1.2;
}
.yolk text {
  fill: #9b1020;
  font-size: 15px;
  font-weight: 800;
  font-family: Outfit, sans-serif;
}
.pct {
  position: absolute;
  left: 50%;
  bottom: -2px;
  transform: translateX(-50%);
  font-size: 10px;
  font-weight: 800;
  color: #fff;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.45);
  transition: opacity 0.3s;
}
.incubating .shell {
  filter: saturate(0.75) brightness(1.06);
}
.ready:not(.hatched):hover {
  transform: translateY(-5px) scale(1.05);
}
.hatched {
  animation: none;
}
.hatched .seam {
  opacity: 1;
  stroke-dashoffset: 0;
  transition: stroke-dashoffset 0.45s ease, opacity 0.2s;
}
.hatched .shell.top {
  transform: translate(-11px, -18px) rotate(-20deg);
}
.hatched .shell.bottom {
  transform: translate(10px, 14px) rotate(14deg);
}
.hatched .yolk {
  opacity: 1;
  transform: scale(1);
}
.hatched .pct,
.hatched .halo {
  opacity: 0;
}

@keyframes bob {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-6px);
  }
}
</style>
