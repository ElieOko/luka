<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import HatchingEgg from '@/components/network/HatchingEgg.vue'
import MarketingNav from '@/components/layout/MarketingNav.vue'
import SiteFooter from '@/components/layout/SiteFooter.vue'
import { PAID_PLANS, STARTER_PLAN } from '@/data/plans'
import { seedNetwork } from '@/domain/valueChain'

const hatched = ref(new Set(['amina']))
function toggleEgg(id: string) {
  const next = new Set(hatched.value)
  if (next.has(id)) next.delete(id)
  else next.add(id)
  hatched.value = next
}

const mockOffers = [
  { role: 'Analyste risque', company: 'Rawbank', city: 'Kinshasa', contract: 'CDI' },
  { role: 'Ingénieur réseau', company: 'Vodacom', city: 'Lubumbashi', contract: 'CDD' },
  { role: 'Géologue junior', company: 'Minière', city: 'Kolwezi', contract: 'Stage' },
  { role: 'Chargé de programmes', company: 'ONG', city: 'Goma', contract: 'CDI' },
]
const previewEggs = seedNetwork()
</script>

<template>
  <div class="site">
    <MarketingNav />
    <main>
      <section class="hero">
        <div class="copy">
          <p class="kicker">Première version · République démocratique du Congo</p>
          <h1>L’emploi, lu clairement.<br />La chaîne, construite humainement.</h1>
          <p class="lead">
            Luka suit un métier, ouvre les offres Casanayo, et met en relation les savoir-faire —
            Kinshasa, Lubumbashi, Goma, et la diaspora qui travaille avec le pays.
          </p>
          <div class="actions">
            <RouterLink class="primary" to="/auth?signup=1">Créer un compte</RouterLink>
            <RouterLink class="ghost" to="/auth">Se connecter</RouterLink>
          </div>
          <ul class="proof">
            <li>SMS, sans mot de passe</li>
            <li>RDC d’abord · diaspora bienvenue</li>
            <li>Radar d’offres + chaîne de valeur</li>
          </ul>
        </div>
        <div class="preview" aria-hidden="true">
          <div class="chrome">
            <aside>
              <strong>Luka</strong>
              <span class="on">Tableau de bord</span>
              <span>Offres</span>
              <span>Chaîne</span>
              <span>Marché</span>
            </aside>
            <div class="board">
              <header>
                <input disabled placeholder="Rechercher un poste, une entreprise…" />
                <b>Grace</b>
              </header>
              <div class="kpis">
                <article><small>Offres ouvertes</small><strong>128</strong></article>
                <article><small>Métier suivi</small><strong>Finance</strong></article>
                <article><small>Ville</small><strong>Kinshasa</strong></article>
              </div>
              <table>
                <thead>
                  <tr>
                    <th>Poste</th>
                    <th>Entreprise</th>
                    <th>Ville</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="row in mockOffers" :key="row.role">
                    <td>{{ row.role }}</td>
                    <td>{{ row.company }}</td>
                    <td>{{ row.city }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </section>

      <section class="stats">
        <div class="inner row">
          <p><strong>1 métier</strong> suivi à la fois</p>
          <p><strong>RDC</strong> — le terrain, les villes, le marché</p>
          <p><strong>Diaspora</strong> — le pont vers le pays</p>
          <p><strong>60 %</strong> de profil pour éclore</p>
        </div>
      </section>

      <section id="mission" class="mission">
        <div class="inner">
          <header class="sec wide">
            <p class="kicker">Ce que Luka veut atteindre</p>
            <h2>Plus qu’un agrégateur d’offres : emploi, orientation, et chaîne humaine.</h2>
            <p>
              Luka naît pour la République démocratique du Congo. Il lit le marché du travail avec des données
              Casanayo, mais il ne s’arrête pas à une liste de postes. Il aide aussi les jeunes et les actifs à se
              situer, à choisir une filière, et à trouver les bonnes personnes pour compléter une idée — à Kinshasa,
              à Lubumbashi, à Goma, et depuis la diaspora.
            </p>
          </header>
          <div class="mission-grid">
            <article>
              <h3>Emploi lisible</h3>
              <p>
                Un métier, une ville, un radar d’ouvertures filtrées. Les professionnels voient les contrats, les
                entreprises et les tendements par secteur. L’objectif : réduire le temps perdu à chercher « où » et
                « comment » postuler.
              </p>
            </article>
            <article>
              <h3>Orientation continuée</h3>
              <p>
                Pour les apprenants : news MIT, personas d’orientation, conseils hebdomadaires, lecture longue sur
                le web. Luka répond à la question « qu’est-ce que je peux devenir ? » avant « où est l’offre ? ».
              </p>
            </article>
            <article>
              <h3>Chaîne de valeur humaine</h3>
              <p>
                Chaque compte est un œuf autour des maillons de la chaîne. À 60 % de profil, il éclot : compétences
                visibles, réseau (cercle, chaîne, étoile…), fiches de contact et opportunités concrètes.
              </p>
            </article>
            <article>
              <h3>Diaspora ↔ terrain</h3>
              <p>
                Bruxelles, Paris, Johannesburg ne sont pas des exceptions : ce sont des ponts. Luka relie les savoirs
                exportés (logiciel, marketing, droit) aux sources et flux sur le territoire congolais.
              </p>
            </article>
            <article>
              <h3>Données &amp; confiance</h3>
              <p>
                Authentification SMS, profil certifiable, respect de la vie privée. Les recruteurs et les pairs ne voient
                que ce que le seuil d’éclosion autorise — pas un flux brut de données personnelles.
              </p>
            </article>
            <article>
              <h3>Deux interfaces, un compte</h3>
              <p>
                L’application mobile pour le geste quotidien ; le web pour la lecture, l’analyse et la projection plein
                écran (carte, globe 3D, timeline). Même rouge Luka, même logique Radar / Chaîne.
              </p>
            </article>
          </div>
        </div>
      </section>

      <section id="offres" class="band">
        <div class="inner">
          <header class="sec">
            <p class="kicker">Produit</p>
            <h2>Deux vues. Un même rouge.</h2>
            <p>Le radar des ouvertures reste intact. Une seconde vue relie les personnes qui complètent la chaîne.</p>
          </header>
          <div class="grid3">
            <article>
              <h3>Radar</h3>
              <p>Offres ciblées, tendances, analyses. Un métier, une ville, un tableau de bord — comme une plateforme de marché.</p>
            </article>
            <article>
              <h3>Chaîne</h3>
              <p>Des œufs. Quand un profil atteint 60 %, il éclot : on voit ce que la personne sait faire, puis on la relie.</p>
            </article>
            <article>
              <h3>RDC + diaspora</h3>
              <p>Le pays d’abord. Bruxelles, Paris, Johannesburg : ceux qui veulent compléter la chaîne depuis l’extérieur.</p>
            </article>
          </div>
        </div>
      </section>

      <section id="chaine" class="inner nest-sec">
        <header class="sec">
          <p class="kicker">Mise en relation</p>
          <h2>La valeur se construit en éclosions.</h2>
          <p>
            Mines, logistique, finance, logiciel, droit — chaque maillon est une personne.
            Un œuf n’éclot que si le compte est assez complet.
          </p>
        </header>
        <div class="nest">
          <HatchingEgg
            v-for="node in previewEggs"
            :key="node.id"
            :node="node"
            :hatched="hatched.has(node.id)"
            @select="toggleEgg(node.id)"
          />
        </div>
        <p class="caption">Amina, Kolwezi · 92 % — éclose. Les autres attendent un clic, ou un profil plus plein.</p>
      </section>

      <section id="fonctionnement" class="inner steps">
        <header class="sec">
          <h2>Trois gestes</h2>
          <p>Le même parcours que l’app, dans une interface de plateforme.</p>
        </header>
        <ol>
          <li><strong>Compte SMS</strong><span>Numéro congolais, depuis Kinshasa ou depuis l’étranger.</span></li>
          <li><strong>Métier et ville</strong><span>Un métier. La RDC d’abord. Les préférences partent à l’API.</span></li>
          <li><strong>Radar ou chaîne</strong><span>Les offres d’un côté. Les œufs de l’autre.</span></li>
        </ol>
      </section>

      <section id="tarifs" class="inner pricing">
        <header class="sec">
          <h2>Tarifs</h2>
          <p>Gratuit pour commencer. Étudiant 3&nbsp;$ · Professionnel 5&nbsp;$.</p>
        </header>
        <div class="plans">
          <article>
            <h3>{{ STARTER_PLAN.name }}</h3>
            <p class="price">{{ STARTER_PLAN.priceLabel }}</p>
            <ul>
              <li v-for="perk in STARTER_PLAN.perks" :key="perk">{{ perk }}</li>
            </ul>
          </article>
          <article v-for="plan in PAID_PLANS" :key="plan.id" :class="{ hi: plan.highlight }">
            <p v-if="plan.highlight" class="tag">Recommandé</p>
            <h3>{{ plan.name }}</h3>
            <p class="price">{{ plan.priceLabel }} <small>{{ plan.period }}</small></p>
            <ul>
              <li v-for="perk in plan.perks" :key="perk">{{ perk }}</li>
            </ul>
            <RouterLink to="/auth?signup=1">Commencer</RouterLink>
          </article>
        </div>
      </section>

      <section class="cta-band">
        <div class="inner">
          <h2>Entre dans la chaîne.</h2>
          <p>Crée un compte, choisis un métier, et Luka ouvre le radar — puis les œufs.</p>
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
  max-width: var(--content);
  margin: 0 auto;
  padding: 56px 28px 72px;
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  gap: 56px;
  align-items: center;
}
.kicker {
  color: var(--luka-red);
  font-weight: 800;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  font-size: 11px;
  margin: 0 0 14px;
}
h1 {
  font-size: clamp(36px, 4.8vw, 56px);
  line-height: 1.04;
  letter-spacing: -0.045em;
  margin: 0 0 18px;
  font-weight: 800;
}
.lead {
  font-size: 18px;
  color: var(--luka-muted);
  line-height: 1.6;
  max-width: 46ch;
  margin: 0;
}
.actions {
  display: flex;
  gap: 12px;
  margin: 32px 0 18px;
}
.primary,
.ghost {
  text-decoration: none;
  height: 48px;
  padding: 0 22px;
  border-radius: 999px;
  display: inline-flex;
  align-items: center;
  font-weight: 700;
}
.primary {
  background: var(--luka-red);
  color: #fff;
}
.ghost {
  border: 1px solid var(--line);
  background: #fff;
}
.proof {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 20px;
  padding: 0;
  margin: 0;
  list-style: none;
  color: var(--luka-muted);
  font-size: 13px;
}
.proof li {
  white-space: nowrap;
}
.preview {
  position: relative;
}
.chrome {
  display: grid;
  grid-template-columns: 124px 1fr;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 20px;
  box-shadow: var(--shadow);
  min-height: 400px;
  overflow: hidden;
}
.chrome aside {
  background: #faf7f7;
  border-right: 1px solid var(--line);
  padding: 20px 14px;
  display: grid;
  align-content: start;
  gap: 10px;
  font-size: 12px;
  color: var(--luka-muted);
}
.chrome aside strong {
  color: var(--luka-ink);
  font-size: 15px;
  margin-bottom: 6px;
}
.chrome aside .on {
  color: var(--luka-red);
  font-weight: 700;
}
.board {
  padding: 16px 18px 20px;
}
.board header {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 14px;
}
.board header input {
  flex: 1;
  height: 34px;
  border-radius: 999px;
  border: 1px solid var(--line);
  padding: 0 12px;
  background: var(--canvas);
  font-size: 12px;
}
.kpis {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 14px;
}
.kpis article {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 8px 10px;
  display: grid;
}
.kpis small {
  color: var(--luka-muted);
  font-size: 10px;
}
.kpis strong {
  font-size: 16px;
}
table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
}
th {
  text-align: left;
  color: var(--luka-muted);
  font-weight: 600;
  padding: 6px 0;
  border-bottom: 1px solid var(--line);
}
td {
  padding: 9px 0;
  border-bottom: 1px solid var(--line);
}
.stats {
  border-block: 1px solid var(--line);
  background: #fff;
}
.row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  padding: 26px 28px;
}
.row p {
  margin: 0;
  color: var(--luka-muted);
  font-size: 14px;
}
.mission {
  background: #fff;
  border-block: 1px solid var(--line);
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
  transform: skewY(-1.2deg);
  box-shadow: var(--shadow);
}
.sec.wide {
  max-width: 68ch;
}
.band {
  background: var(--canvas);
}
.inner {
  max-width: var(--content);
  margin: 0 auto;
  padding: 80px 28px;
}
.sec {
  max-width: 54ch;
}
.grid3 {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-top: 32px;
}
.grid3 article {
  padding: 26px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: #fff;
}
h2 {
  font-size: 34px;
  letter-spacing: -0.035em;
  margin: 0 0 10px;
}
.sec p,
.grid3 p,
.steps span,
.caption {
  color: var(--luka-muted);
  margin: 0;
  line-height: 1.55;
}
.nest-sec {
  scroll-margin-top: 88px;
}
.nest-sec .nest {
  margin-top: 32px;
  min-height: 280px;
  border-radius: 28px;
  background:
    radial-gradient(circle at 24% 30%, #7a1a28, transparent 46%),
    radial-gradient(circle at 80% 80%, #3d0a12, #14080a 72%);
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
  gap: 8px 18px;
  padding: 28px 16px 20px;
}
.caption {
  margin-top: 14px;
  font-size: 13px;
}
.steps ol {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  padding: 0;
  margin: 32px 0 0;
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
  margin-top: 32px;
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
.tag {
  position: absolute;
  top: 16px;
  right: 16px;
  margin: 0;
  font-size: 11px;
  font-weight: 800;
  color: var(--luka-red);
  letter-spacing: 0.06em;
  text-transform: uppercase;
}
.price {
  font-size: 28px;
  font-weight: 800;
  margin: 8px 0 16px;
}
.price small {
  font-size: 14px;
  color: var(--luka-muted);
  font-weight: 500;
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
  padding: 64px 28px;
  display: grid;
  justify-items: start;
  gap: 10px;
}
.cta-band p {
  margin: 0 0 8px;
  color: rgba(255, 255, 255, 0.72);
}
.cta-band h2 {
  color: #fff;
}
@media (max-width: 960px) {
  .hero,
  .grid3,
  .mission-grid,
  .steps ol,
  .plans,
  .row {
    grid-template-columns: 1fr;
  }
  .chrome {
    grid-template-columns: 1fr;
  }
  .chrome aside {
    display: none;
  }
}
</style>
