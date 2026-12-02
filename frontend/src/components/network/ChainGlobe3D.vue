<script setup lang="ts">
import { TresCanvas } from '@tresjs/core'
import { computed } from 'vue'
import type { NetworkMatch } from '@/domain/valueChain'
import { latLngToVector3 } from '@/domain/chainGeo'

const props = defineProps<{
  matches: NetworkMatch[]
  selectedId?: string | null
}>()

const nodes = computed(() => props.matches.map((item) => item.node))

function spherePos(lat: number, lng: number): [number, number, number] {
  const v = latLngToVector3(lat, lng, 1.08)
  return [v.x, v.y, v.z]
}
</script>

<template>
  <TresCanvas clear-color="#14080a" class="globe">
    <TresPerspectiveCamera :position="[0, 0.4, 3.2]" />
    <TresAmbientLight :intensity="0.55" />
    <TresDirectionalLight :position="[3, 4, 2]" :intensity="1.1" color="#ffe8e0" />
    <TresMesh>
      <TresSphereGeometry :args="[1.05, 48, 48]" />
      <TresMeshStandardMaterial color="#2a1218" :roughness="0.85" :metalness="0.15" />
    </TresMesh>
    <TresMesh v-for="node in nodes" :key="node.id" :position="spherePos(node.latitude, node.longitude)">
      <TresSphereGeometry :args="[node.id === selectedId ? 0.075 : 0.055, 20, 20]" />
      <TresMeshStandardMaterial
        :color="node.completenessPercent >= 60 ? '#e31b23' : '#c4b496'"
        :emissive="node.id === selectedId ? '#e31b23' : '#000000'"
        :emissive-intensity="node.id === selectedId ? 0.45 : 0"
      />
    </TresMesh>
  </TresCanvas>
</template>

<style scoped>
.globe {
  width: 100%;
  height: 280px;
  border-radius: 22px;
  overflow: hidden;
  border: 1px solid var(--line);
  background: #14080a;
}
</style>