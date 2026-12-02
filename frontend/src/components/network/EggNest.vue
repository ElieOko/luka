<script setup lang="ts">
import { computed, ref } from 'vue'
import { defineAsyncComponent } from 'vue'

const ChainGlobe3D = defineAsyncComponent(() => import('@/components/network/ChainGlobe3D.vue'))
import ChainOsmMap from '@/components/network/ChainOsmMap.vue'
import ChainRelationSvg from '@/components/network/ChainRelationSvg.vue'
import ChainTimelineStrip from '@/components/network/ChainTimelineStrip.vue'
import HatchingEgg from '@/components/network/HatchingEgg.vue'
import {
  CHAIN_ROLE_META,
  isHatchable,
  relatedTo,
  type NetworkMatch,
  type NetworkNode,
} from '@/domain/valueChain'
import { cohesionLevel } from '@/domain/chainCohesion'
import { projectNorm } from '@/domain/chainGeo'
import { HATCH_THRESHOLD } from '@/domain/profileCompleteness'

defineProps<{
  matches: NetworkMatch[]
  ownPercent: number
  ownReady: boolean
  learner?: boolean
}>()

const emit = defineEmits<{
  profile: []
}>()

const selected = ref<NetworkNode | null>(null)
const hatched = ref<Set<string>>(new Set())
const fullscreen = ref(false)

const related = computed(() => (selected.value ? relatedTo(selected.value) : []))
const selectedReady = computed(() => Boolean(selected.value && isHatchable(selected.value)))

function open(node: NetworkNode) {
  selected.value = node
  if (isHatchable(node)) {
    const next = new Set(hatched.value)
    next.add(node.id)
    hatched.value = next
  }
}

function close() {
  selected.value = null
}
</script>

<template>
  <section class="wrap">
    <article class="status slant">
      <p class="kicker">Chaîne de valeur · carte · timeline</p>
      <h2>{{ ownReady ? 'Ton œuf peut éclore sur la carte.' : `Ton profil est à ${ownPercent} %.` }}</h2>
      <p>
        Projection OpenStreetMap (RDC), timeline infinie des maillons, et schéma de cohésion après éclosion.
        {{ ownReady ? 'Touche un œuf sur la carte ou le globe.' : `À ${HATCH_THRESHOLD} %, tu entres dans la chaîne.` }}
      </p>
      <div class="bar"><i :style="{ width: `${ownPercent}%` }" /></div>
      <div class="actions">
        <button type="button" class="ghost" @click="fullscreen = true">Plein écran</button>
        <button v-if="!ownReady" type="button" class="cta" @click="emit('profile')">Compléter le profil</button>
      </div>
    </article>

    <div class="stage">
      <ChainOsmMap
        :matches="matches"
        :hatched="hatched"
        :selected-id="selected?.id"
        @select="open"
      />
      <ChainGlobe3D :matches="matches" :selected-id="selected?.id" />
    </div>

    <ChainTimelineStrip />

    <div class="nest-mini" role="list">
      <p class="hint">Éclosion rapide (vue nid)</p>
      <div
        v-for="match in matches"
        :key="match.node.id"
        class="slot"
        :style="{
          left: `${projectNorm(match.node.latitude, match.node.longitude).x * 100}%`,
          top: `${projectNorm(match.node.latitude, match.node.longitude).y * 100}%`,
        }"
      >
        <HatchingEgg
          :node="match.node"
          :hatched="hatched.has(match.node.id)"
          @select="open(match.node)"
        />
      </div>
    </div>

    <div v-if="fullscreen" class="scrim" @click="fullscreen = false">
      <h4>Projection carte — plein écran</h4>
      <ChainOsmMap
        :matches="matches"
        :hatched="hatched"
        :selected-id="selected?.id"
        class="full"
        @select="open"
      />
      <ChainGlobe3D :matches="matches" :selected-id="selected?.id" />
    </div>

    <div v-if="selected" class="sheet-scrim" @click="close">
      <aside class="sheet" @click.stop>
        <button class="close" type="button" @click="close">Fermer</button>
        <template v-if="selectedReady && selected">
          <ChainRelationSvg :center="selected" :links="related" />
          <p class="kicker">Éclosion</p>
          <h3>{{ selected.displayName }}</h3>
          <p class="place">{{ selected.placeLabel }}</p>
          <p class="chip">
            {{ selected.profession.emoji }} {{ selected.profession.title }} ·
            {{ CHAIN_ROLE_META[selected.chainRole].title }}
          </p>
          <p>{{ selected.knowsHow }}</p>
          <h4>Mise en relation</h4>
          <article v-for="item in related" :key="item.node.id" class="match">
            <div>
              <strong>{{ item.node.displayName }}</strong>
              <small>{{ cohesionLevel(item.score).label }} · {{ item.reason }}</small>
              <p>{{ cohesionLevel(item.score).opportunity }}</p>
            </div>
            <b>{{ item.score }}%</b>
          </article>
        </template>
        <template v-else-if="selected">
          <h3>{{ selected.displayName }}</h3>
          <p>Profil à {{ selected.completenessPercent }} % — éclosion à partir de {{ HATCH_THRESHOLD }} %.</p>
        </template>
      </aside>
    </div>
  </section>
</template>

<style scoped>
.wrap {
  display: grid;
  gap: 16px;
}
.status {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 22px;
  position: relative;
  overflow: hidden;
}
.status.slant::before {
  content: '';
  position: absolute;
  inset: 0 auto 0 0;
  width: 6px;
  background: linear-gradient(180deg, var(--luka-red), var(--luka-wine));
  transform: skewY(-6deg);
}
.kicker {
  margin: 0 0 6px;
  color: var(--luka-red);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}
h2,
h3 {
  margin: 0 0 8px;
  letter-spacing: -0.03em;
}
.status p,
.place,
.match small,
.match p {
  margin: 0;
  color: var(--luka-muted);
}
.bar {
  height: 8px;
  background: var(--luka-mist);
  border-radius: 99px;
  overflow: hidden;
  margin: 12px 0;
}
.bar i {
  display: block;
  height: 100%;
  background: var(--luka-red);
}
.actions {
  display: flex;
  gap: 10px;
}
.ghost {
  border: 1px solid var(--line);
  background: #fff;
  height: 40px;
  border-radius: 999px;
  padding: 0 16px;
  font-weight: 700;
}
.cta {
  border: 0;
  background: var(--luka-red);
  color: #fff;
  height: 40px;
  border-radius: 999px;
  padding: 0 16px;
  font-weight: 700;
}
.stage {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 14px;
}
.nest-mini {
  position: relative;
  height: 200px;
  border-radius: 22px;
  background:
    radial-gradient(circle at 24% 30%, #7a1a28, transparent 46%),
    radial-gradient(circle at 80% 80%, #3d0a12, #14080a 72%);
}
.hint {
  position: absolute;
  top: 12px;
  left: 0;
  right: 0;
  text-align: center;
  color: rgba(255, 255, 255, 0.75);
  font-size: 12px;
  margin: 0;
}
.slot {
  position: absolute;
  transform: translate(-50%, -50%) scale(0.72);
}
.scrim {
  position: fixed;
  inset: 0;
  z-index: 50;
  background: rgba(12, 4, 6, 0.92);
  padding: 24px;
  display: grid;
  gap: 12px;
  align-content: start;
  overflow: auto;
}
.scrim h4 {
  color: #fff;
  margin: 0;
}
.sheet-scrim {
  position: fixed;
  inset: 0;
  background: rgba(20, 6, 8, 0.46);
  z-index: 40;
  display: grid;
  justify-items: end;
}
.sheet {
  width: min(460px, 100vw);
  height: 100%;
  background: var(--luka-cream);
  padding: 24px;
  overflow: auto;
  display: grid;
  align-content: start;
  gap: 10px;
}
.close {
  justify-self: end;
  border: 0;
  background: none;
  color: var(--luka-red);
  font-weight: 700;
}
.chip {
  display: inline-flex;
  padding: 8px 12px;
  border-radius: 999px;
  background: var(--luka-mist);
  font-weight: 650;
}
.match {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 12px 14px;
}
.match b {
  color: var(--luka-red);
}
@media (max-width: 900px) {
  .stage {
    grid-template-columns: 1fr;
  }
  .sheet-scrim {
    justify-items: stretch;
    align-items: end;
  }
  .sheet {
    height: min(84vh, 700px);
    border-radius: 20px 20px 0 0;
  }
}
</style>