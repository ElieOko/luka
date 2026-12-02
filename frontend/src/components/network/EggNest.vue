<script setup lang="ts">
import { computed, ref } from 'vue'
import HatchingEgg from '@/components/network/HatchingEgg.vue'
import {
  CHAIN_ROLE_META,
  firstNameOf,
  isHatchable,
  relatedTo,
  type NetworkMatch,
  type NetworkNode,
} from '@/domain/valueChain'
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
    <article class="status">
      <p class="kicker">Chaîne de valeur humaine</p>
      <h2>{{ ownReady ? 'Ton œuf peut éclore.' : `Ton profil est à ${ownPercent} %.` }}</h2>
      <p>
        {{
          ownReady
            ? 'Les profils prêts montrent ce qu’ils savent faire. Clique un œuf pour l’éclore.'
            : `À ${HATCH_THRESHOLD} %, un compte entre dans la chaîne. Complète le tien pour être visible.`
        }}
      </p>
      <div class="bar"><i :style="{ width: `${ownPercent}%` }" /></div>
      <p class="hint">
        {{
          ownReady
            ? 'Prêt à être mis en relation.'
            : `Complète nom, ville, métier, e-mail${learner ? '' : ', CV'}.`
        }}
      </p>
    </article>

    <div class="nest" role="list">
      <p class="hint-nest">Clique un œuf pour l’éclore</p>
      <div
        v-for="match in matches"
        :key="match.node.id"
        class="slot"
        :style="{ left: `${match.node.x}%`, top: `${match.node.y}%` }"
      >
        <HatchingEgg
          :node="match.node"
          :hatched="hatched.has(match.node.id)"
          @select="open(match.node)"
        />
      </div>
    </div>
    <p class="legend"><span class="gold" /> Prêt à éclore <span class="mute" /> Encore incubé</p>

    <div v-if="selected" class="scrim" @click="close">
      <aside class="sheet" @click.stop>
        <button class="close" type="button" @click="close">Fermer</button>
        <template v-if="selectedReady && selected">
          <p class="kicker">Éclosion</p>
          <h3>{{ selected.displayName }}</h3>
          <p class="place">{{ selected.placeLabel }}</p>
          <p class="chip">
            {{ selected.profession.emoji }} {{ selected.profession.title }} ·
            {{ CHAIN_ROLE_META[selected.chainRole].title }}
          </p>
          <h4>Ce que {{ firstNameOf(selected.displayName) }} sait faire</h4>
          <p>{{ selected.knowsHow }}</p>
          <div class="skills">
            <span v-for="skill in selected.skills" :key="skill">{{ skill }}</span>
          </div>
          <h4>Mise en relation</h4>
          <p class="muted">Des profils qui complètent la chaîne — pas un clone, un maillon.</p>
          <article v-for="item in related" :key="item.node.id" class="match">
            <div>
              <strong>{{ item.node.displayName }}</strong>
              <small>{{ item.node.profession.title }} · {{ item.node.placeLabel }}</small>
              <p>{{ item.reason }}</p>
            </div>
            <b>{{ item.score }} %</b>
          </article>
        </template>
        <template v-else-if="selected">
          <p class="kicker">Encore incubé</p>
          <h3>{{ selected.displayName }}</h3>
          <p>
            Ce profil est à {{ selected.completenessPercent }} %. L’œuf n’éclot qu’à partir de
            {{ HATCH_THRESHOLD }} %.
          </p>
          <div class="bar"><i :style="{ width: `${selected.completenessPercent}%` }" /></div>
          <p class="muted">On ne voit pas encore le savoir-faire. La chaîne se construit quand les comptes sont assez complets.</p>
          <button v-if="!ownReady" class="cta" type="button" @click="emit('profile')">
            Compléter mon profil ({{ ownPercent }} %)
          </button>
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
  padding: 20px 22px;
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
h2 {
  font-size: 24px;
}
.status p,
.muted {
  margin: 0;
  color: var(--luka-muted);
}
.bar {
  height: 8px;
  background: var(--luka-mist);
  border-radius: 99px;
  overflow: hidden;
  margin: 12px 0 8px;
}
.bar i {
  display: block;
  height: 100%;
  background: var(--luka-red);
}
.hint {
  font-weight: 650;
  color: var(--luka-ink) !important;
}
.nest {
  position: relative;
  height: 460px;
  border-radius: 28px;
  overflow: hidden;
  background:
    radial-gradient(circle at 30% 20%, #7a1a28, transparent 42%),
    radial-gradient(circle at 80% 80%, #3d0a12, #14080a 70%);
  box-shadow: var(--shadow);
}
.hint-nest {
  position: absolute;
  top: 16px;
  left: 0;
  right: 0;
  margin: 0;
  text-align: center;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 650;
  font-size: 13px;
}
.slot {
  position: absolute;
  transform: translate(-50%, -50%);
}
.legend {
  display: flex;
  gap: 16px;
  align-items: center;
  color: var(--luka-muted);
  font-size: 13px;
  margin: 0;
}
.legend span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
  margin-right: 6px;
}
.gold {
  background: var(--luka-gold);
}
.mute {
  background: #c9b4b6;
  margin-left: 10px;
}
.scrim {
  position: fixed;
  inset: 0;
  background: rgba(20, 6, 8, 0.46);
  z-index: 40;
  display: grid;
  justify-items: end;
}
.sheet {
  width: min(440px, 100vw);
  height: 100%;
  background: var(--luka-cream);
  padding: 28px 24px;
  overflow: auto;
  display: grid;
  align-content: start;
  gap: 10px;
  animation: rise 0.35s var(--ease);
}
.close {
  justify-self: end;
  border: 0;
  background: none;
  color: var(--luka-red);
  font-weight: 700;
}
.place {
  margin: 0;
  color: var(--luka-muted);
}
.chip {
  display: inline-flex;
  margin: 0;
  padding: 8px 12px;
  border-radius: 999px;
  background: var(--luka-mist);
  font-weight: 650;
}
h4 {
  margin: 10px 0 0;
}
.skills {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.skills span {
  border-radius: 999px;
  background: #fff;
  border: 1px solid var(--line);
  padding: 6px 10px;
  font-size: 13px;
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
.match small,
.match p {
  display: block;
  color: var(--luka-muted);
  margin: 2px 0 0;
}
.match b {
  color: var(--luka-red);
}
.cta {
  margin-top: 8px;
  border: 0;
  background: var(--luka-red);
  color: #fff;
  height: 44px;
  border-radius: 12px;
  font-weight: 700;
}
@media (max-width: 720px) {
  .nest {
    height: 380px;
  }
  .scrim {
    justify-items: stretch;
    align-items: end;
  }
  .sheet {
    height: min(78vh, 640px);
    border-radius: 20px 20px 0 0;
  }
}
</style>
