<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import LukaLogo from '@/components/brand/LukaLogo.vue'

defineProps<{
  solid?: boolean
  showSearch?: boolean
}>()

const emit = defineEmits<{ search: [query: string] }>()

const query = ref('')

function submitSearch() {
  emit('search', query.value)
}
</script>

<template>
  <div class="wrap" :class="{ solid }">
    <div class="top">
      <div class="top-inner">
        <span>Professionnels &amp; apprenants</span>
        <span class="dot">·</span>
        <RouterLink to="/reseaux">Annuaire des réseaux</RouterLink>
        <span class="dot">·</span>
        <a href="/#fonctionnement">Comment ça marche</a>
      </div>
    </div>
    <header class="nav">
      <div class="inner">
        <RouterLink to="/" class="brand" aria-label="Luka accueil">
          <LukaLogo :height="30" :light="!solid" />
        </RouterLink>
        <nav class="links">
          <RouterLink to="/">Accueil</RouterLink>
          <a href="/#mission">Mission</a>
          <RouterLink to="/reseaux">Réseaux</RouterLink>
          <a href="/#tarifs">Tarifs</a>
        </nav>
        <form v-if="showSearch" class="search" @submit.prevent="submitSearch">
          <input v-model="query" type="search" placeholder="Rechercher un réseau…" />
          <button type="submit">OK</button>
        </form>
        <div class="cta">
          <RouterLink to="/auth" class="ghost">Connexion</RouterLink>
          <RouterLink to="/auth?signup=1" class="primary">Créer un compte</RouterLink>
        </div>
      </div>
    </header>
  </div>
</template>

<style scoped>
.wrap {
  position: sticky;
  top: 0;
  z-index: 30;
}
.wrap:not(.solid) .nav {
  background: linear-gradient(180deg, rgba(61, 10, 18, 0.92), rgba(61, 10, 18, 0.85));
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.wrap.solid .nav {
  background: #fff;
  border-bottom: 1px solid var(--line);
}
.wrap.solid .links a,
.wrap.solid .top a {
  color: var(--luka-muted);
}
.top {
  background: #fff;
  border-bottom: 1px solid var(--line);
  font-size: 12px;
}
.top-inner {
  max-width: var(--content);
  margin: 0 auto;
  padding: 8px 28px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  color: var(--luka-muted);
}
.top a {
  color: var(--luka-red-deep);
  font-weight: 600;
  text-decoration: none;
}
.dot {
  opacity: 0.4;
}
.nav .inner {
  max-width: var(--content);
  margin: 0 auto;
  min-height: var(--nav);
  padding: 0 28px;
  display: flex;
  align-items: center;
  gap: 20px;
}
.links {
  display: flex;
  gap: 18px;
  flex: 1;
}
.links a {
  text-decoration: none;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
}
.links a:hover,
.links a.router-link-active {
  color: #fff;
}
.wrap.solid .links a:hover,
.wrap.solid .links a.router-link-active {
  color: var(--luka-red);
}
.search {
  display: none;
  align-items: center;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 999px;
  padding: 4px 4px 4px 14px;
  gap: 6px;
  min-width: 200px;
}
.wrap.solid .search {
  display: flex;
  background: var(--canvas);
  border: 1px solid var(--line);
}
.search input {
  border: 0;
  background: transparent;
  color: #fff;
  width: 140px;
  font-size: 13px;
}
.wrap.solid .search input {
  color: var(--luka-ink);
  width: 160px;
}
.search button {
  border: 0;
  background: var(--luka-red);
  color: #fff;
  font-weight: 800;
  border-radius: 999px;
  padding: 8px 14px;
  font-size: 12px;
}
.cta {
  display: flex;
  gap: 10px;
  align-items: center;
}
.primary {
  text-decoration: none;
  background: var(--luka-red);
  color: #fff;
  font-weight: 700;
  border-radius: 999px;
  padding: 10px 16px;
  font-size: 14px;
}
.ghost {
  text-decoration: none;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(255, 255, 255, 0.35);
  border-radius: 999px;
  padding: 9px 14px;
  font-size: 14px;
}
.wrap.solid .ghost {
  color: var(--luka-muted);
  border-color: var(--line);
  background: #fff;
}
@media (max-width: 900px) {
  .links,
  .search {
    display: none !important;
  }
}
</style>