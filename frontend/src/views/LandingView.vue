<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import MarketingNav from '@/components/layout/MarketingNav.vue'
import SiteFooter from '@/components/layout/SiteFooter.vue'
import NetworkShowcaseCard from '@/components/marketing/NetworkShowcaseCard.vue'
import { PAID_PLANS, STARTER_PLAN } from '@/data/plans'
import { initials, networkClusters, showcaseNodes } from '@/data/networkShowcase'

const router = useRouter()
const search = ref('')

const showcase = showcaseNodes(9)
const clusters = networkClusters()

const quickLinks = [
  { icon: '⛏️', label: 'Source', hint: 'Matières & mines' },
  { icon: '🔧', label: 'Savoir-faire', hint: 'Ateliers & tech' },
  { icon: '🚚', label: 'Flux', hint: 'Logistique RDC' },
  { icon: '📣', label: 'Marché', hint: 'Diaspora & export' },
  { icon: '⚖️', label: 'Garde', hint: 'Finance & droit' },
  { icon: '🎓', label: 'Orientation', hint: 'Apprenants MIT' },
  { icon: '📊', label: 'Radar', hint: 'Offres Casanayo' },
  { icon: '🥚', label: 'Chaîne', hint: 'Œuf & maillons' },
  { icon: '🌍', label: 'Diaspora', hint: 'Ponts internationaux' },
  { icon: '📱', label: 'Mobile', hint: 'Gestes quotidiens' },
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
        <div class="hero-inner">
          <p class="kicker">République démocratique du Congo · diaspora</p>
          <h1>Votre emploi, votre orientation et vos chaînes de valeur — au même endroit.</h1>
          <p class="lead">
            Comme un portail institutionnel moderne : un radar d’offres, des œufs qui éclosent à 60 % de profil, et des
            réseaux de personnes complémentaires (initiales sur le graphe, fiches après connexion).
          </p>
          <form class="hero-search" @submit.prevent="onSearch(search)">
            <input v-model="search" type="search" placeholder="Rechercher un réseau, un métier, une ville…" />
            <button type="submit">Rechercher</button>
          </form>
          <div class="hero-cta">
            <RouterLink class="primary" to="/auth?signup=1">Créer un compte</RouterLink>
            <RouterLink class="ghost" to="/auth">Se connecter</RouterLink>
            <RouterLink class="link" to="/reseaux">Explorer les réseaux démo →</RouterLink>
          </div>
        </div>
      </section>

      <div class="tricolor" aria-hidden="true" />

      <section class="quick inner">
        <div class="quick-grid">
          <RouterLink v-for="item in quickLinks" :key="item.label" class="quick-card" to="/reseaux">
            <span class="ico">{{ item.icon }}</span>
            <strong>{{ item.label }}</strong>
            <small>{{ item.hint }}</small>
          </RouterLink>
        </div>
      </section>

      <section id="reseaux" class="inner networks">
        <header class="sec-head">
          <div>
            <p class="kicker dark">Exemples de réseaux</p>
            <h2>Réseaux les plus actifs</h2>
            <p>Profils démo issus de la chaîne Luka — clique « Voir le maillon » pour agrandir sans quitter la page.</p>
          </div>
          <RouterLink to="/reseaux">Tout l’annuaire →</RouterLink>
        </header>
        <div class="showcase">
          <NetworkShowcaseCard v-for="node in showcase" :key="node.id" :node="node" />
        </div>
      </section>

      <section class="cluster-band">
        <div class="inner">
          <h2>Chaînes types</h2>
          <p class="sub">Quatre maillons publics pour comprendre comment une chaîne se construit.</p>
          <div class="cluster-grid">
            <article v-for="c in clusters" :key="c.id">
              <span class="tag">{{ c.tag }}</span>
              <h3>{{ c.title }}</h3>
              <p>{{ c.description }}</p>
              <div class="inis">
                <span v-for="m in c.members" :key="m.id">{{ initials(m.displayName) }}</span>
              </div>
            </article>
          </div>
        </div>
      </section>

      <section class="stats">
        <div class="inner row">
          <p><strong>60 %</strong> de profil pour éclore</p>
          <p><strong>RDC</strong> — villes et marché réel</p>
          <p><strong>Diaspora</strong> — Bruxelles, Paris, JHB</p>
          <p><strong>SMS</strong> — sans mot de passe</p>
        </div>
      </section>

      <section id="mission" class="mission inner">
        <header class="sec wide">
          <p class="kicker dark">Ce que Luka veut atteindre</p>
          <h2>Plus qu’un agrégateur d’offres : emploi, orientation, chaîne humaine.</h2>
          <p>
            Luka lit Casanayo, oriente les apprenants, et relie les savoir-faire — Kinshasa, Lubumbashi, Goma, et les
            ponts diaspora.
          </p>
        </header>
        <div class="mission-grid">
          <article>
            <h3>Emploi lisible</h3>
            <p>Un métier, une ville, un radar. Les professionnels voient contrats et tendances sans perdre de temps.</p>
          </article>
          <article>
            <h3>Orientation</h3>
            <p>News MIT, personas, conseils hebdomadaires — « qu’est-ce que je peux devenir ? » avant « où postuler ? ».</p>
          </article>
          <article>
            <h3>Chaîne de valeur</h3>
            <p>Œuf, maillons, réseau multi-formes. Initiales sur le graphe ; contacts selon votre zone.</p>
          </article>
          <article>
            <h3>Diaspora ↔ terrain</h3>
            <p>Logiciel, marketing, droit exportés vers les sources et flux congolais.</p>
          </article>
          <article>
            <h3>Confiance</h3>
            <p>SMS, profil certifiable, partage champ par champ — pas un flux brut de données.</p>
          </article>
          <article>
            <h3>Mobile + web</h3>
            <p>Mobile pour le geste ; web pour l’annuaire, la lecture et les chaînes plein cadre.</p>
          </article>
        </div>
      </section>

      <section id="offres" class="band inner">
        <header class="sec">
          <p class="kicker dark">Produit</p>
          <h2>Deux vues. Un même rouge.</h2>
          <p>Radar des ouvertures · Chaîne des personnes qui complètent la valeur.</p>
        </header>
        <div class="grid3">
          <article><h3>Radar</h3><p>Offres, tendances, analyses — une plateforme de marché.</p></article>
          <article><h3>Chaîne</h3><p>Œufs et maillons : à 60 %, compétences visibles et réseau activé.</p></article>
          <article><h3>RDC + diaspora</h3><p>Le pays d’abord, puis ceux qui construisent depuis l’étranger.</p></article>
        </div>
      </section>

      <section id="fonctionnement" class="inner steps">
        <header class="sec"><h2>Comment ça marche</h2><p>Trois gestes, même logique que l’app.</p></header>
        <ol>
          <li><strong>Compte SMS</strong><span>Numéro congolais ou diaspora.</span></li>
          <li><strong>Métier et ville</strong><span>Préférences synchronisées avec l’API.</span></li>
          <li><strong>Radar ou chaîne</strong><span>Offres d’un côté, réseaux de l’autre.</span></li>
        </ol>
      </section>

      <section id="tarifs" class="inner pricing">
        <header class="sec"><h2>Tarifs</h2><p>Gratuit pour commencer · Étudiant 3&nbsp;$ · Pro 5&nbsp;$.</p></header>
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
        <div class="inner">
          <h2>Entre dans la chaîne.</h2>
          <p>Crée un compte, choisis un métier — le radar puis les réseaux s’ouvrent.</p>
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
  overflow-x: clip;
}
.hero {
  background: linear-gradient(165deg, var(--luka-red) 0%, var(--luka-red-deep) 42%, var(--luka-wine) 100%);
  color: #fff;
  padding: 40px 28px 64px;
}
.hero-inner {
  max-width: 720px;
  margin: 0 auto;
  text-align: center;
}
.kicker {
  color: rgba(255, 255, 255, 0.75);
  font-weight: 800;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  font-size: 11px;
  margin: 0 0 14px;
}
.kicker.dark {
  color: var(--luka-red);
}
h1 {
  font-size: clamp(30px, 4.5vw, 48px);
  line-height: 1.08;
  letter-spacing: -0.04em;
  margin: 0 0 16px;
  font-weight: 800;
}
.lead {
  font-size: 17px;
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.55;
  margin: 0 auto 28px;
  max-width: 52ch;
}
.hero-search {
  display: flex;
  max-width: 560px;
  margin: 0 auto 20px;
  background: #fff;
  border-radius: 999px;
  padding: 6px;
  gap: 6px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.2);
}
.hero-search input {
  flex: 1;
  border: 0;
  padding: 14px 18px;
  border-radius: 999px;
  font-size: 15px;
}
.hero-search button {
  border: 0;
  background: var(--luka-red);
  color: #fff;
  font-weight: 800;
  border-radius: 999px;
  padding: 0 22px;
  cursor: pointer;
}
.hero-cta {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 12px;
  align-items: center;
}
.primary,
.ghost,
.link {
  text-decoration: none;
  height: 46px;
  padding: 0 20px;
  border-radius: 999px;
  display: inline-flex;
  align-items: center;
  font-weight: 700;
  font-size: 14px;
}
.hero .primary {
  background: #fff;
  color: var(--luka-red-deep);
}
.hero .ghost {
  border: 1px solid rgba(255, 255, 255, 0.5);
  color: #fff;
}
.link {
  color: rgba(255, 255, 255, 0.88);
  height: auto;
  padding: 8px;
}
.tricolor {
  height: 5px;
  background: linear-gradient(90deg, #f7d618 0 33%, #007fff 33% 66%, var(--luka-red) 66% 100%);
}
.quick {
  padding: 32px 28px 8px;
  margin-top: -24px;
  position: relative;
  z-index: 2;
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 20px;
  padding: 20px;
  box-shadow: var(--shadow);
}
.quick-card {
  text-decoration: none;
  color: inherit;
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 14px 10px;
  display: grid;
  gap: 4px;
  justify-items: center;
  text-align: center;
  transition: border-color 0.2s var(--ease);
}
.quick-card:hover {
  border-color: var(--luka-red);
}
.ico {
  font-size: 22px;
}
.quick-card small {
  font-size: 11px;
  color: var(--luka-muted);
}
.inner {
  max-width: var(--content);
  margin: 0 auto;
  padding: 56px 28px;
}
.sec-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 28px;
}
.sec-head a {
  color: var(--luka-red);
  font-weight: 700;
  text-decoration: none;
  white-space: nowrap;
}
h2 {
  font-size: 32px;
  letter-spacing: -0.03em;
  margin: 0 0 8px;
}
.sec-head p,
.sec p {
  color: var(--luka-muted);
  margin: 0;
  line-height: 1.5;
}
.showcase {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
.cluster-band {
  background: #fff;
  border-block: 1px solid var(--line);
  padding: 48px 0;
}
.sub {
  color: var(--luka-muted);
  margin: 0 0 24px;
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
}
.tag {
  font-size: 11px;
  font-weight: 800;
  color: var(--luka-red);
  text-transform: uppercase;
}
.inis {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}
.inis span {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: var(--luka-mist);
  border: 2px solid var(--luka-red);
  display: grid;
  place-items: center;
  font-size: 11px;
  font-weight: 800;
  color: var(--luka-red-deep);
}
.stats {
  border-block: 1px solid var(--line);
  background: var(--canvas);
}
.row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}
.row p {
  margin: 0;
  color: var(--luka-muted);
  font-size: 14px;
}
.mission-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-top: 28px;
}
.mission-grid article {
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 22px;
  background: #fff;
  box-shadow: var(--shadow);
}
.band {
  background: var(--canvas);
}
.grid3 {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-top: 24px;
}
.grid3 article {
  padding: 24px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: #fff;
}
.steps ol {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  padding: 0;
  margin: 24px 0 0;
  list-style: none;
  counter-reset: step;
}
.steps li {
  border: 1px solid var(--line);
  background: #fff;
  border-radius: var(--radius);
  padding: 24px;
  counter-increment: step;
  display: grid;
  gap: 8px;
}
.steps li::before {
  content: counter(step);
  color: var(--luka-red);
  font-weight: 800;
}
.plans {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-top: 24px;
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
  background: #fff8f8;
}
.plans .tag {
  position: absolute;
  top: 16px;
  right: 16px;
}
.price {
  font-size: 28px;
  font-weight: 800;
  margin: 8px 0 16px;
}
.plans ul {
  padding: 0;
  margin: 0 0 18px;
  list-style: none;
  color: var(--luka-muted);
  display: grid;
  gap: 8px;
}
.plans a {
  color: var(--luka-red);
  font-weight: 700;
  text-decoration: none;
}
.cta-band {
  background: var(--luka-wine);
  color: #fff;
}
.cta-band .inner {
  display: grid;
  gap: 10px;
  justify-items: start;
}
.cta-band p {
  margin: 0;
  color: rgba(255, 255, 255, 0.72);
}
.cta-band .primary {
  background: var(--luka-red);
  color: #fff;
  margin-top: 8px;
}
@media (max-width: 960px) {
  .quick-grid,
  .showcase,
  .cluster-grid,
  .mission-grid,
  .grid3,
  .steps ol,
  .plans,
  .row {
    grid-template-columns: 1fr;
  }
  .sec-head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>