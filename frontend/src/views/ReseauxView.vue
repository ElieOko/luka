<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import MarketingNav from '@/components/layout/MarketingNav.vue'
import SiteFooter from '@/components/layout/SiteFooter.vue'
import NetworkShowcaseCard from '@/components/marketing/NetworkShowcaseCard.vue'
import NetworkFormsShowcase from '@/components/marketing/NetworkFormsShowcase.vue'
import { initials, networkClusters, nodesByRole, roleLabel, showcaseNodes } from '@/data/networkShowcase'
import type { ChainRole } from '@/domain/valueChain'

const route = useRoute()
const q = ref('')
onMounted(() => {
  const v = route.query.q
  if (typeof v === 'string') q.value = v
})
const category = ref<ChainRole | 'ALL'>('ALL')

const roles = Object.keys(nodesByRole()) as ChainRole[]

const nodes = computed(() => {
  let list = category.value === 'ALL' ? showcaseNodes(24) : nodesByRole()[category.value] ?? []
  const needle = q.value.trim().toLowerCase()
  if (!needle) return list
  return list.filter(
    (n) =>
      n.displayName.toLowerCase().includes(needle) ||
      n.city.toLowerCase().includes(needle) ||
      n.profession.title.toLowerCase().includes(needle) ||
      roleLabel(n.chainRole).toLowerCase().includes(needle),
  )
})

const clusters = computed(() => networkClusters())
</script>

<template>
  <div class="site">
    <MarketingNav solid show-search @search="(v) => (q = v)" />
    <header class="hero">
      <div class="hero-bg" aria-hidden="true" />
      <div class="inner hero-content">
        <p class="kicker">Annuaire · chaînes de valeur</p>
        <h1>Réseaux et maillons exemplaires</h1>
        <p class="lead">
          Parcourez des chaînes publiques types — initiales sur le graphe, fiche complète après connexion.
          Kinshasa, Lubumbashi, diaspora.
        </p>
        <div class="search">
          <input v-model="q" type="search" placeholder="Rechercher un métier, une ville, un maillon…" />
          <span class="ok">OK</span>
        </div>
      </div>
    </header>

    <section class="inner demo">
      <NetworkFormsShowcase />
    </section>

    <section class="stats inner">
      <article>
        <strong>{{ showcaseNodes(24).length }}</strong>
        <span>Profils démo</span>
      </article>
      <article>
        <strong>{{ clusters.length }}</strong>
        <span>Chaînes types</span>
      </article>
      <article>
        <strong>5</strong>
        <span>Rôles de maillon</span>
      </article>
    </section>

    <div class="layout inner">
      <aside class="side">
        <h2>Catégories</h2>
        <button type="button" :class="{ on: category === 'ALL' }" @click="category = 'ALL'">Tous les réseaux</button>
        <button
          v-for="r in roles"
          :key="r"
          type="button"
          :class="{ on: category === r }"
          @click="category = r"
        >
          {{ roleLabel(r) }}
          <small>{{ (nodesByRole()[r] ?? []).length }}</small>
        </button>
        <p class="note">Exemples statiques — les chaînes réelles arrivent avec le backend.</p>
      </aside>

      <section class="main">
        <header class="row">
          <h2>{{ category === 'ALL' ? 'Tous les profils' : roleLabel(category) }}</h2>
          <RouterLink to="/auth?signup=1">Créer ma chaîne →</RouterLink>
        </header>
        <div class="grid">
          <NetworkShowcaseCard v-for="node in nodes" :key="node.id" :node="node" />
        </div>
        <p v-if="!nodes.length" class="empty">Aucun résultat pour « {{ q }} ».</p>
      </section>
    </div>

    <section class="clusters inner">
      <h2>Chaînes types</h2>
      <div class="clist">
        <article v-for="c in clusters" :key="c.id">
          <p class="tag">{{ c.tag }}</p>
          <h3>{{ c.title }}</h3>
          <p>{{ c.description }}</p>
          <div class="inis">
            <span v-for="m in c.members" :key="m.id" :title="m.placeLabel">{{ initials(m.displayName) }}</span>
          </div>
        </article>
      </div>
    </section>

    <SiteFooter />
  </div>
</template>

<style scoped>
.site {
  background: var(--canvas);
}
.demo {
  padding-top: 24px;
}
.hero {
  color: #fff;
  padding: 48px 0 56px;
  position: relative;
  overflow: hidden;
}
.hero-bg {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(160deg, rgba(61, 10, 18, 0.92), rgba(157, 16, 32, 0.78)),
    url('/images/onboarding_kinshasa_2.jpg') center / cover no-repeat;
}
.hero-content {
  position: relative;
  z-index: 1;
}
.hero::after {
  content: '';
  position: absolute;
  right: -40px;
  top: 20px;
  width: 280px;
  height: 280px;
  opacity: 0.08;
  background: radial-gradient(circle, #fff 0%, transparent 70%);
  pointer-events: none;
}
.inner {
  max-width: var(--content);
  margin: 0 auto;
  padding: 0 28px;
}
.kicker {
  margin: 0 0 8px;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.72);
}
h1 {
  margin: 0 0 12px;
  font-size: clamp(32px, 4vw, 44px);
  letter-spacing: -0.03em;
}
.lead {
  margin: 0 0 24px;
  max-width: 52ch;
  color: rgba(255, 255, 255, 0.78);
  line-height: 1.55;
}
.search {
  display: flex;
  max-width: 560px;
  background: #fff;
  border-radius: 999px;
  padding: 6px;
  gap: 6px;
}
.search input {
  flex: 1;
  border: 0;
  padding: 12px 16px;
  border-radius: 999px;
  font-size: 15px;
}
.ok {
  display: grid;
  place-items: center;
  padding: 0 22px;
  background: var(--luka-red);
  color: #fff;
  font-weight: 800;
  border-radius: 999px;
}
.stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-top: -28px;
  position: relative;
  z-index: 1;
  padding-bottom: 32px;
}
.stats article {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 20px;
  box-shadow: var(--shadow);
  display: grid;
  gap: 4px;
}
.stats strong {
  font-size: 28px;
  color: var(--luka-red);
}
.stats span {
  color: var(--luka-muted);
  font-size: 14px;
}
.layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 28px;
  padding: 40px 28px 56px;
}
.side {
  display: grid;
  gap: 8px;
  align-content: start;
}
.side h2 {
  margin: 0 0 8px;
  font-size: 13px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--luka-muted);
}
.side button {
  display: flex;
  justify-content: space-between;
  align-items: center;
  text-align: left;
  border: 1px solid var(--line);
  background: #fff;
  border-radius: 12px;
  padding: 10px 12px;
  font-weight: 600;
  cursor: pointer;
}
.side button.on {
  border-color: var(--luka-red);
  background: #fff6f6;
  color: var(--luka-red-deep);
}
.side small {
  color: var(--luka-muted);
  font-weight: 700;
}
.note {
  margin-top: 12px;
  font-size: 12px;
  color: var(--luka-muted);
  line-height: 1.4;
}
.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}
.row a {
  color: var(--luka-red);
  font-weight: 700;
  text-decoration: none;
}
.grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.empty {
  color: var(--luka-muted);
}
.clusters {
  padding: 48px 28px 80px;
  border-top: 1px solid var(--line);
  background: #fff;
}
.clist {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 24px;
}
.clist article {
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 20px;
}
.tag {
  margin: 0 0 8px;
  font-size: 11px;
  font-weight: 800;
  color: var(--luka-red);
  text-transform: uppercase;
}
.inis {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}
.inis span {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--luka-mist);
  border: 2px solid var(--luka-red);
  display: grid;
  place-items: center;
  font-size: 11px;
  font-weight: 800;
  color: var(--luka-red-deep);
}
@media (max-width: 900px) {
  .layout,
  .grid,
  .clist,
  .stats {
    grid-template-columns: 1fr;
  }
}
</style>