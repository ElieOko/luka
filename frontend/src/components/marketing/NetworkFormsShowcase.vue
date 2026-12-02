<script setup lang="ts">
import { computed, ref } from 'vue'
import ValueChainNetwork from '@/components/valuechain/ValueChainNetwork.vue'
import ProfileCard from '@/components/valuechain/ProfileCard.vue'
import LukaIcon from '@/components/ui/LukaIcon.vue'
import { SHAPES, type ShapeKey } from '@/domain/valuechain/layouts'
import type { ViewerKey } from '@/domain/valuechain/model'
import { demoActiveRelations, demoNetworkPeople, demoRecommendedRelations, demoRoles } from '@/data/networkDemo'

const shape = ref<ShapeKey>('circle')
const selectedId = ref<string>('amina')
const relations = ref(demoActiveRelations())
const recommended = demoRecommendedRelations()
const viewer = ref<ViewerKey>('same')

const people = demoNetworkPeople()
const roles = demoRoles()
const shown = computed(() => people.find((p) => p.id === selectedId.value) ?? people[0])

function toggleRelation(key: string) {
  const next = new Set(relations.value)
  if (next.has(key)) next.delete(key)
  else if (recommended.has(key)) next.add(key)
  relations.value = next
}

const shapeIcon: Record<ShapeKey, string> = {
  circle: 'mdi:circle-outline',
  chain: 'mdi:timeline-arrow',
  star: 'mdi:star-four-points-outline',
  cluster: 'mdi:chart-scatter-plot',
  wave: 'mdi:sine-wave',
}
</script>

<template>
  <div class="showcase-panel">
    <div class="toolbar">
      <span class="lbl"><LukaIcon icon="mdi:vector-polyline" :size="18" /> Forme du réseau</span>
      <div class="pills">
        <button
          v-for="(meta, key) in SHAPES"
          :key="key"
          type="button"
          :class="{ on: shape === key }"
          @click="shape = key as ShapeKey"
        >
          <LukaIcon :icon="shapeIcon[key as ShapeKey]" :size="16" />
          {{ meta.label }}
        </button>
      </div>
    </div>
    <p class="cap">{{ SHAPES[shape].caption }}</p>
    <div class="frame">
      <ValueChainNetwork
        :people="people"
        :roles="roles"
        :relations="relations"
        :recommended="recommended"
        :shape="shape"
        :selected-id="selectedId"
        :expanded="true"
        @select="selectedId = $event"
        @toggle="toggleRelation"
      />
    </div>
    <p class="hint">
      <LukaIcon icon="mdi:gesture-tap" :size="16" />
      Trait = relation · nœud = initiales · fiche détaillée ci-dessous.
    </p>
    <div class="viewer-bar">
      <span>Voir la fiche comme</span>
      <button type="button" :class="{ on: viewer === 'owner' }" @click="viewer = 'owner'">Mon profil</button>
      <button type="button" :class="{ on: viewer === 'same' }" @click="viewer = 'same'">Même zone</button>
      <button type="button" :class="{ on: viewer === 'other' }" @click="viewer = 'other'">Autre zone</button>
    </div>
    <ProfileCard
      v-if="shown"
      :person="shown"
      :role-label="roles[shown.id] ?? shown.roleHint ?? ''"
      :viewer="viewer"
    />
  </div>
</template>

<style scoped>
.showcase-panel {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 20px;
  padding: 22px;
  box-shadow: 0 24px 60px rgba(28, 17, 19, 0.08);
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 14px;
  margin-bottom: 6px;
}
.lbl {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: var(--luka-muted);
}
.pills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.pills button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 600;
  border-radius: 10px;
  border: 1px solid var(--line);
  background: #fff;
  color: var(--luka-ink);
  cursor: pointer;
  transition: border-color 0.15s, background 0.15s;
}
.pills button.on {
  border: 2px solid var(--k-bright);
  background: var(--k-blush);
  color: var(--k-deep);
}
.cap {
  margin: 0 0 10px;
  font-size: 13px;
  color: var(--luka-muted);
  min-height: 1.25em;
}
.frame {
  background: #f7f4f4;
  border-radius: 14px;
  padding: 10px;
  border: 1px solid var(--line);
}
.hint {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 10px 0 14px;
  font-size: 13px;
  color: var(--luka-muted);
}
.viewer-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 13px;
  color: var(--luka-muted);
}
.viewer-bar button {
  padding: 6px 12px;
  border-radius: 8px;
  border: 1px solid var(--line);
  background: #fff;
  font-weight: 600;
  font-size: 13px;
  cursor: pointer;
}
.viewer-bar button.on {
  border: 2px solid var(--k-bright);
  background: var(--k-blush);
  color: var(--k-deep);
}
</style>