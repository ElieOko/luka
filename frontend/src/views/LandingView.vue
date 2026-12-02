<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import MarketingNav from '@/components/layout/MarketingNav.vue'
import SiteFooter from '@/components/layout/SiteFooter.vue'
import NetworkFormsShowcase from '@/components/marketing/NetworkFormsShowcase.vue'
import NetworkShowcaseCard from '@/components/marketing/NetworkShowcaseCard.vue'
import LukaIcon from '@/components/ui/LukaIcon.vue'
import { PAID_PLANS, STARTER_PLAN } from '@/data/plans'
import { networkClusters, showcaseNodes } from '@/data/networkShowcase'

const router = useRouter()
const search = ref('')
const showcase = showcaseNodes(6)
const clusters = networkClusters()

const pillars = [
  { icon: 'mdi:briefcase-search-outline', label: 'Emploi', hint: 'Radar Casanayo' },
  { icon: 'mdi:school-outline', label: 'Orientation', hint: 'News & filières' },
  { icon: 'mdi:circle-multiple-outline', label: 'Chaîne', hint: 'Œuf · 60 %' },
  { icon: 'mdi:graph-outline', label: 'Réseaux', hint: 'Formes & liens' },
  { icon: 'mdi:earth-africa', label: 'Diaspora', hint: 'Ponts actifs' },
  { icon: 'mdi:shield-check-outline', label: 'Confiance', hint: 'SMS · partage' },
]

function onSearch(q: string) {
  void router.push({ path: '/reseaux', query: q ? { q } : {} })
}
</script>

<template>
  <div class="site">
    <MarketingNav />
    <main>
      <section class="hero">
        <div class="hero-bg" aria-hidden="true" />
        <div class="hero-inner">
          <div class="hero-copy">
            <p class="kicker">Luka · RDC &amp; diaspora</p>
            <h1>Emploi, orientation et chaînes de valeur — dans une interface nette.</h1>
            <p class="lead">
              Offres filtrées par métier et ville. Profils qui éclosent à 60&nbsp;%. Réseaux en cercle, chaîne, étoile,
              grappe ou vague — comme dans l’app, directement sur l’accueil.
            </p>
            <form class="hero-search" @submit.prevent="onSearch(search)">
              <LukaIcon icon="mdi:magnify" :size="20" />
              <input v-model="search" type="search" placeholder="Chercher un réseau, un métier, une ville…" />
              <button type="submit">Rechercher</button>
            </form>
            <div class="hero-cta">
              <RouterLink class="primary" to="/auth?signup=1">Créer un compte</RouterLink>
              <RouterLink class="ghost" to="/auth">Connexion</RouterLink>
            </div>
          </div>
          <div class="hero-graph">
            <NetworkFormsShowcase />
          </div>
        </div>
      </section>

      <section class="pillars inner">
        <RouterLink v-for="p in pillars" :key="p.label" class="pillar" to="/reseaux">
          <LukaIcon :icon="p.icon" :size="26" />
          <div>
            <strong>{{ p.label }}</strong>
            <small>{{ p.hint }}</small>
          </div>
        </RouterLink>
      </section>

      <section id="reseaux" class="inner catalog">
        <header class="sec-head">
          <div>
            <p class="kicker dark">Annuaire démo</p>
            <h2>Profils sur la chaîne</h2>
            <p>Cartes extensibles — initiales sur le graphe, détail au clic.</p>
          </div>
          <RouterLink to="/reseaux" class="more">Tout voir <LukaIcon icon="mdi:arrow-right" :size="18" /></RouterLink>
        </header>
        <div class="showcase">
          <NetworkShowcaseCard v-for="node in showcase" :key="node.id" :node="node" />
        </div>
      </section>

      <section class="banner-mid">
        <div class="banner-bg" aria-hidden="true" />
        <div class="inner banner-copy">
          <h2>Des chaînes types pour chaque écosystème</h2>
          <p>Minière, métropole, diaspora, agriculture — exemples avant vos propres chaînes publiques ou privées.</p>
        </div>
      </section>

      <section class="inner clusters">
        <div class="cluster-grid">
          <article v-for="c in clusters" :key="c.id">
            <span class="tag">{{ c.tag }}</span>
            <h3>{{ c.title }}</h3>
            <p>{{ c.description }}</p>
            <RouterLink to="/reseaux">Explorer</RouterLink>
          </article>
        </div>
      </section>

      <section id="mission" class="mission inner">
        <header class="sec wide">
          <p class="kicker dark">Mission</p>
          <h2>Plateforme d’emploi et d’orientation, pas seulement une liste d’annonces.</h2>
        </header>
        <div class="mission-grid">
          <article><LukaIcon icon="mdi:table" /><h3>Radar</h3><p>Offres et tendances par métier.</p></article>
          <article><LukaIcon icon="mdi:compass-outline" /><h3>Orientation</h3><p>Conseils et filières pour apprenants.</p></article>
          <article><LukaIcon icon="mdi:vector-link" /><h3>Chaîne</h3><p>Maillons, œuf, relations entre pairs.</p></article>
        </div>
      </section>

      <section id="tarifs" class="inner pricing">
        <header class="sec"><h2>Tarifs</h2></header>
        <div class="plans">
          <article>
            <h3>{{ STARTER_PLAN.name }}</h3>
            <p class="price">{{ STARTER_PLAN.priceLabel }}</p>
            <ul><li v-for="perk in STARTER_PLAN.perks" :key="perk">{{ perk }}</li></ul>
          </article>
          <article v-for="plan in PAID_PLANS" :key="plan.id" :class="{ hi: plan.highlight }">
            <p v-if="plan.highlight" class="tag">Recommandé</p>
            <h3>{{ plan.name }}</h3>
            <p class="price">{{ plan.priceLabel }} <small>{{ plan.period }}</small></p>
            <ul><li v-for="perk in plan.perks" :key="perk">{{ perk }}</li></ul>
            <RouterLink to="/auth?signup=1">Commencer</RouterLink>
          </article>
        </div>
      </section>

      <section class="cta-band">
        <div class="cta-bg" aria-hidden="true" />
        <div class="inner cta-inner">
          <h2>Rejoignez un maillon.</h2>
          <p>Compte SMS, profil, puis Radar ou Chaîne dans l’espace connecté.</p>
          <RouterLink class="primary" to="/auth?signup=1">Créer un compte</RouterLink>
        </div>
      </section>
    </main>
    <SiteFooter />
  </div>
</template>

<style scoped>
.site {
  background: var(--canvas);
}
.hero {
  position: relative;
  color: #fff;
  padding: 48px 0 72px;
  overflow: hidden;
}
.hero-bg {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(115deg, rgba(61, 10, 18, 0.94) 0%, rgba(157, 16, 32, 0.82) 48%, rgba(227, 27, 35, 0.45) 100%),
    url('/images/onboarding_kinshasa_1.jpg') center / cover no-repeat;
}
.hero-inner {
  position: relative;
  z-index: 1;
  max-width: 1240px;
  margin: 0 auto;
  padding: 0 28px;
  display: grid;
  grid-template-columns: minmax(280px, 0.95fr) minmax(320px, 1.05fr);
  gap: 40px;
  align-items: start;
}
.kicker {
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.72);
  margin: 0 0 12px;
}
.kicker.dark {
  color: var(--luka-red);
}
h1 {
  margin: 0 0 14px;
  font-size: clamp(32px, 3.8vw, 46px);
  line-height: 1.06;
  letter-spacing: -0.035em;
  font-weight: 800;
}
.lead {
  margin: 0 0 22px;
  font-size: 16px;
  line-height: 1.55;
  color: rgba(255, 255, 255, 0.86);
  max-width: 48ch;
}
.hero-search {
  display: flex;
  align-items: center;
  gap: 8px;
  max-width: 480px;
  background: #fff;
  border-radius: 999px;
  padding: 6px 6px 6px 16px;
  color: var(--luka-ink);
  margin-bottom: 18px;
}
.hero-search input {
  flex: 1;
  border: 0;
  font-size: 15px;
  min-width: 0;
}
.hero-search button {
  border: 0;
  background: var(--luka-red);
  color: #fff;
  font-weight: 800;
  border-radius: 999px;
  padding: 12px 20px;
  cursor: pointer;
}
.hero-cta {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.hero-cta .primary {
  background: #fff;
  color: var(--luka-red-deep);
  text-decoration: none;
  font-weight: 700;
  padding: 12px 20px;
  border-radius: 999px;
}
.hero-cta .ghost {
  border: 1px solid rgba(255, 255, 255, 0.45);
  color: #fff;
  text-decoration: none;
  font-weight: 700;
  padding: 11px 18px;
  border-radius: 999px;
}
.hero-graph :deep(.showcase-panel) {
  border: none;
  box-shadow: 0 32px 80px rgba(0, 0, 0, 0.35);
}
.inner {
  max-width: var(--content);
  margin: 0 auto;
  padding: 56px 28px;
}
.pillars {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  margin-top: -36px;
  position: relative;
  z-index: 2;
}
.pillar {
  text-decoration: none;
  color: inherit;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  text-align: center;
  box-shadow: var(--shadow);
  transition: border-color 0.2s;
}
.pillar:hover {
  border-color: var(--luka-red);
}
.pillar strong {
  font-size: 14px;
}
.pillar small {
  font-size: 11px;
  color: var(--luka-muted);
}
.sec-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 24px;
}
.sec-head h2 {
  margin: 0 0 6px;
  font-size: 30px;
  letter-spacing: -0.03em;
}
.sec-head p {
  margin: 0;
  color: var(--luka-muted);
}
.more {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--luka-red);
  font-weight: 700;
  text-decoration: none;
}
.showcase {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
.banner-mid {
  position: relative;
  padding: 72px 0;
  overflow: hidden;
}
.banner-bg {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(28, 17, 19, 0.88), rgba(157, 16, 32, 0.75)),
    url('/images/hero_career.jpg') center / cover no-repeat;
  display: block;
}
.banner-copy {
  position: relative;
  z-index: 1;
  color: #fff;
}
.banner-copy h2 {
  margin: 0 0 10px;
  font-size: 28px;
}
.banner-copy p {
  margin: 0;
  max-width: 52ch;
  color: rgba(255, 255, 255, 0.8);
}
.cluster-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.cluster-grid article {
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 22px;
  background: #fff;
}
.tag {
  font-size: 11px;
  font-weight: 800;
  color: var(--luka-red);
  text-transform: uppercase;
}
.cluster-grid a {
  color: var(--luka-red);
  font-weight: 700;
  text-decoration: none;
}
.mission-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-top: 24px;
}
.mission-grid article {
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 22px;
  background: #fff;
  display: grid;
  gap: 8px;
}
.mission-grid h3 {
  margin: 0;
}
.mission-grid p {
  margin: 0;
  color: var(--luka-muted);
  font-size: 14px;
}
.plans {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-top: 20px;
}
.plans article {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 18px;
  padding: 24px;
  position: relative;
}
.plans .hi {
  border-color: var(--luka-red);
}
.price {
  font-size: 28px;
  font-weight: 800;
}
.cta-band {
  position: relative;
  overflow: hidden;
}
.cta-bg {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(160deg, var(--luka-wine), var(--luka-red-deep)),
    url('/images/onboarding_kinshasa_3.jpg') center / cover no-repeat;
  opacity: 1;
}
.cta-inner {
  position: relative;
  z-index: 1;
  color: #fff;
  padding: 64px 28px;
}
.cta-inner p {
  margin: 0 0 16px;
  color: rgba(255, 255, 255, 0.78);
}
.cta-inner .primary {
  display: inline-flex;
  padding: 12px 22px;
  background: #fff;
  color: var(--luka-red-deep);
  border-radius: 999px;
  font-weight: 800;
  text-decoration: none;
}
@media (max-width: 1040px) {
  .hero-inner {
    grid-template-columns: 1fr;
  }
  .pillars {
    grid-template-columns: repeat(3, 1fr);
  }
  .showcase,
  .mission-grid,
  .plans,
  .cluster-grid {
    grid-template-columns: 1fr;
  }
}
</style>