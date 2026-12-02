<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { NetworkMatch, NetworkNode } from '@/domain/valueChain'
import { cohesionLevel } from '@/domain/chainCohesion'

const props = defineProps<{
  center: NetworkNode
  links: NetworkMatch[]
}>()

const progress = ref(0)

watch(
  () => props.center.id,
  () => {
    progress.value = 0
    requestAnimationFrame(function step() {
      progress.value = Math.min(1, progress.value + 0.04)
      if (progress.value < 1) requestAnimationFrame(step)
    })
  },
  { immediate: true },
)

const layout = computed(() =>
  props.links.map((match, index) => {
    const angle = (-Math.PI / 2 + (index * (Math.PI * 2)) / Math.max(1, props.links.length))
    return {
      match,
      x: 160 + Math.cos(angle) * 105,
      y: 110 + Math.sin(angle) * 78,
      cohesion: cohesionLevel(match.score),
    }
  }),
)
</script>

<template>
  <div class="graph">
    <h4>Schéma logique</h4>
    <svg viewBox="0 0 320 220" role="img" aria-label="Liens de cohésion">
      <circle cx="160" cy="112" r="12" fill="#e31b23" />
      <g v-for="item in layout" :key="item.match.node.id">
        <path
          :d="`M160 112 Q ${(160 + item.x) / 2} ${(112 + item.y) / 2 - 18}, ${item.x} ${item.y}`"
          fill="none"
          :stroke="item.cohesion.level === 'STRONG' ? '#2e7d32' : item.cohesion.level === 'GROWING' ? '#d4a45a' : '#9e9e9e'"
          stroke-width="3"
          stroke-linecap="round"
          :pathLength="1"
          :stroke-dasharray="1"
          :stroke-dashoffset="1 - progress"
        />
        <circle :cx="item.x" :cy="item.y" r="9" :fill="item.cohesion.level === 'STRONG' ? '#2e7d32' : '#e31b23'" />
      </g>
    </svg>
    <ul>
      <li v-for="item in layout" :key="item.match.node.id">
        <strong>{{ item.match.node.displayName }}</strong> — {{ item.cohesion.label }} ({{ item.match.score }} %)
        <span>{{ item.cohesion.opportunity }}</span>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.graph h4 {
  margin: 0 0 8px;
}
svg {
  width: 100%;
  max-width: 360px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
}
ul {
  margin: 10px 0 0;
  padding: 0;
  list-style: none;
  display: grid;
  gap: 8px;
}
li span {
  display: block;
  color: var(--luka-muted);
  font-size: 13px;
}
</style>