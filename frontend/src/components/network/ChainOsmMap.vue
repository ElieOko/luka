<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'
import L from 'leaflet'
import type { NetworkMatch, NetworkNode } from '@/domain/valueChain'
import { CHAIN_BOUNDS } from '@/domain/chainGeo'

const props = defineProps<{
  matches: NetworkMatch[]
  hatched: Set<string>
  selectedId?: string | null
}>()

const emit = defineEmits<{
  select: [node: NetworkNode]
}>()

const host = ref<HTMLDivElement | null>(null)
let map: L.Map | null = null
const markers = ref<L.Marker[]>([])

function bounds() {
  return L.latLngBounds(
    [CHAIN_BOUNDS.minLat, CHAIN_BOUNDS.minLng],
    [CHAIN_BOUNDS.maxLat, CHAIN_BOUNDS.maxLng],
  )
}

function refreshMarkers() {
  if (!map) return
  markers.value.forEach((m) => m.remove())
  markers.value = []
  props.matches.forEach((match) => {
    const node = match.node
    const icon = L.divIcon({
      className: 'egg-pin',
      html: `<span class="${props.hatched.has(node.id) ? 'on' : ''}">${node.completenessPercent}%</span>`,
      iconSize: [36, 36],
    })
    const marker = L.marker([node.latitude, node.longitude], { icon }).addTo(map!)
    marker.on('click', () => emit('select', node))
    markers.value.push(marker)
  })
}

onMounted(() => {
  if (!host.value) return
  map = L.map(host.value, { zoomControl: false, attributionControl: true }).fitBounds(bounds())
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '© OpenStreetMap',
  }).addTo(map)
  refreshMarkers()
})

watch(() => [props.matches, props.hatched], refreshMarkers, { deep: true })

onUnmounted(() => {
  map?.remove()
  map = null
})
</script>

<template>
  <div class="map-card">
    <div ref="host" class="map" />
  </div>
</template>

<style scoped>
.map-card {
  position: relative;
  border-radius: 22px;
  overflow: hidden;
  border: 1px solid var(--line);
  transform: rotate(-1.5deg);
  box-shadow: var(--shadow);
}
.map {
  height: 340px;
  width: 100%;
  background: #ddd;
}
.overlay-eggs {
  display: none;
}
:global(.egg-pin span) {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #fff8f4;
  border: 2px solid var(--luka-red);
  font-size: 9px;
  font-weight: 800;
  color: var(--luka-red-deep);
}
:global(.egg-pin span.on) {
  background: var(--luka-red);
  color: #fff;
}
</style>