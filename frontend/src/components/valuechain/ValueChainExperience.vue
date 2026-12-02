<script setup lang="ts">
import { computed, ref } from 'vue'
import ValueChainEgg from '@/components/valuechain/ValueChainEgg.vue'
import ValueChainNetwork from '@/components/valuechain/ValueChainNetwork.vue'
import ProfileCard from '@/components/valuechain/ProfileCard.vue'
import { coverage, join, leave, members, relationKey, type StackedChain, type VcPerson } from '@/domain/valuechain/model'
import type { ShapeKey } from '@/domain/valuechain/layouts'
import { SHAPES } from '@/domain/valuechain/layouts'
import {
  HATCH_THRESHOLD_CHAIN,
  bootstrapStackedChains,
  canJoinChain,
  discoverExtra,
  meFromProfile,
  nodesToPeople,
  viewerFor,
} from '@/domain/valuechain/lukaSeed'
import type { UserProfile } from '@/domain/models'

const props = defineProps<{
  ownPercent: number
  profile: UserProfile | null
}>()

const emit = defineEmits<{ profile: [] }>()

const chains = ref<StackedChain[]>(bootstrapStackedChains())
const people = ref<Record<string, VcPerson>>({ ...nodesToPeople(), me: meFromProfile(props.profile) })
const selectedChainId = ref(chains.value[0]!.id)
const relations = ref(new Set<string>())
const shape = ref<ShapeKey>('circle')
const selectedPerson = ref<string | null>(null)
const requested = ref(new Set<string>())

const canJoin = computed(() => canJoinChain(props.ownPercent))
const hatched = computed(() => coverage(chains.value) >= HATCH_THRESHOLD_CHAIN)

const memberList = computed(() => members(chains.value))
const netPeople = computed(() => memberList.value.map((m) => people.value[m.personId]!).filter(Boolean))
const roles = computed(() => Object.fromEntries(memberList.value.map((m) => [m.personId, m.label])))
const recommended = computed(() => {
  const out = new Set<string>()
  for (let i = 0; i < netPeople.value.length - 1; i++) {
    out.add(relationKey(netPeople.value[i]!.id, netPeople.value[i + 1]!.id))
  }
  return out
})

const shown = computed(() => {
  const id = selectedPerson.value ?? netPeople.value[0]?.id
  return id ? people.value[id] : null
})

function onLinkClick({ chainId, linkId }: { chainId: string; linkId: string }) {
  if (!canJoin.value) {
    emit('profile')
    return
  }
  const chain = chains.value.find((c) => c.id === chainId)
  const link = chain?.links.find((l) => l.id === linkId)
  if (!link) return
  if (!link.personId) chains.value = join(chains.value, chainId, linkId, 'me')
  else if (link.personId === 'me') chains.value = leave(chains.value, chainId, linkId)
  else selectedPerson.value = link.personId
}

async function addChain() {
  const extra = await discoverExtra(chains.value.map((c) => c.id))
  if (extra) {
    chains.value = [...chains.value, extra]
    selectedChainId.value = extra.id
  }
}

function toggleRelation(key: string) {
  const next = new Set(relations.value)
  if (next.has(key)) next.delete(key)
  else next.add(key)
  relations.value = next
}
</script>

<template>
  <section class="wrap">
    <article class="status">
      <p class="kicker">Chaîne de valeur · œuf · réseau</p>
      <h2>
        {{
          canJoin
            ? `Profil à ${ownPercent} % — tu peux tenir un maillon.`
            : `Ton profil est à ${ownPercent} %.`
        }}
      </h2>
      <p>
        Prends un maillon libre, fais éclore l’œuf quand la couverture atteint 60 %, puis explore le réseau (cercle,
        chaîne, étoile, grappe, vague) et les fiches de cohésion.
      </p>
      <button v-if="!canJoin" type="button" class="cta" @click="emit('profile')">Compléter le profil</button>
    </article>

    <ValueChainEgg
      :chains="chains"
      :people="people"
      :selected-id="selectedChainId"
      :threshold="HATCH_THRESHOLD_CHAIN"
      @select="selectedChainId = $event"
      @link-click="onLinkClick"
      @add="addChain"
    />

    <div v-if="hatched" class="network-block">
      <h3>Réseau de la chaîne</h3>
      <div class="chips">
        <button
          v-for="(meta, key) in SHAPES"
          :key="key"
          type="button"
          :class="{ on: shape === key }"
          @click="shape = key as ShapeKey"
        >
          {{ meta.label }}
        </button>
      </div>
      <p class="cap">{{ SHAPES[shape].caption }}</p>
      <ValueChainNetwork
        :people="netPeople"
        :roles="roles"
        :relations="relations"
        :recommended="recommended"
        :shape="shape"
        :selected-id="shown?.id"
        @select="selectedPerson = $event"
        @toggle="toggleRelation"
      />
      <p class="hint">Touche un trait pour établir ou retirer une relation, un profil pour ouvrir sa fiche.</p>
      <ProfileCard
        v-if="shown"
        :person="shown"
        :role-label="roles[shown.id] || shown.roleHint || ''"
        :viewer="viewerFor(profile, shown)"
        :request-sent="requested.has(shown.id)"
        @contact="requested = new Set([...requested, shown.id])"
        @toggle-share="
          (f) => {
            const current = shown
            if (!current || current.id !== 'me') return
            const p = people.me!
            const shared = p.shared.includes(f) ? p.shared.filter((x) => x !== f) : [...p.shared, f]
            people = { ...people, me: { ...p, shared } }
          }
        "
      />
    </div>
  </section>
</template>

<style scoped>
.wrap {
  display: grid;
  gap: 18px;
}
.status {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 22px;
  position: relative;
  overflow: hidden;
}
.status::before {
  content: '';
  position: absolute;
  inset: 0 auto 0 0;
  width: 6px;
  background: linear-gradient(180deg, var(--k-bright), var(--k-deep));
  transform: skewY(-6deg);
}
.kicker {
  margin: 0 0 6px;
  color: var(--k-deep);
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
.status p {
  margin: 0;
  color: var(--luka-muted);
}
.cta {
  margin-top: 12px;
  border: 0;
  background: var(--k-deep);
  color: #fff;
  height: 40px;
  border-radius: 999px;
  padding: 0 18px;
  font-weight: 700;
  cursor: pointer;
}
.network-block {
  display: grid;
  gap: 12px;
}
.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.chips button {
  border: 1px solid var(--k-rose);
  background: #fff;
  border-radius: 999px;
  padding: 6px 12px;
  cursor: pointer;
  font-weight: 600;
  color: var(--k-ink);
}
.chips button.on {
  background: var(--k-blush);
  border-color: var(--k-bright);
}
.cap,
.hint {
  margin: 0;
  font-size: 13px;
  color: var(--k-ink-soft);
}
</style>