<script setup lang="ts">
import { computed, ref } from 'vue'
import type { NetworkNode } from '@/domain/valueChain'
import { isHatchable } from '@/domain/valueChain'
import { initials, roleLabel } from '@/data/networkShowcase'
import LukaIcon from '@/components/ui/LukaIcon.vue'

const props = defineProps<{
  node: NetworkNode
  compact?: boolean
}>()

const expanded = ref(false)
const ready = computed(() => isHatchable(props.node))
const ini = computed(() => initials(props.node.displayName))
</script>

<template>
  <article class="card" :class="{ expanded, compact }">
    <div class="head">
      <span class="avatar" :class="{ ready }" aria-hidden="true">{{ ini }}</span>
      <p v-if="ready" class="badge">Éclos</p>
      <p v-else class="badge ghost">{{ node.completenessPercent }} %</p>
    </div>
    <p class="role">
      <LukaIcon icon="mdi:label-outline" :size="14" />
      {{ roleLabel(node.chainRole) }}
    </p>
    <h3>{{ node.placeLabel }}</h3>
    <p class="desc">{{ node.knowsHow }}</p>
    <footer>
      <span>{{ node.profession.title }}</span>
      <button type="button" @click="expanded = !expanded">
        {{ expanded ? 'Réduire' : 'Voir le maillon' }}
      </button>
    </footer>
    <div v-if="expanded" class="more">
      <p><strong>Profil</strong> — initiales {{ ini }} (nom complet après connexion).</p>
      <ul>
        <li v-for="s in node.skills.slice(0, 4)" :key="s">{{ s }}</li>
      </ul>
    </div>
  </article>
</template>

<style scoped>
.card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 18px;
  padding: 20px;
  box-shadow: 0 12px 32px rgba(28, 17, 19, 0.06);
  display: grid;
  gap: 8px;
  align-content: start;
  transition: border-color 0.2s var(--ease), box-shadow 0.2s var(--ease);
}
.card:hover {
  border-color: rgba(227, 27, 35, 0.35);
  box-shadow: 0 16px 40px rgba(157, 16, 32, 0.1);
}
.card.expanded {
  border-color: var(--luka-red);
}
.head {
  display: flex;
  align-items: center;
  gap: 10px;
}
.avatar {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: var(--luka-mist);
  border: 2px solid var(--line);
  display: grid;
  place-items: center;
  font-weight: 800;
  color: var(--luka-red-deep);
  letter-spacing: 0.02em;
}
.avatar.ready {
  background: linear-gradient(145deg, #fff0f0, var(--luka-mist));
  border-color: var(--luka-red);
}
.badge {
  margin: 0;
  margin-left: auto;
  font-size: 11px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: var(--luka-red);
  background: #fff4f4;
  padding: 4px 8px;
  border-radius: 999px;
}
.badge.ghost {
  color: var(--luka-muted);
  background: var(--canvas);
}
.role {
  margin: 0;
  font-size: 12px;
  font-weight: 700;
  color: var(--luka-red);
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
h3 {
  margin: 0;
  font-size: 17px;
  letter-spacing: -0.02em;
}
.desc {
  margin: 0;
  font-size: 14px;
  line-height: 1.45;
  color: var(--luka-muted);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.card.expanded .desc {
  -webkit-line-clamp: unset;
}
footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  padding-top: 8px;
  border-top: 1px solid var(--line);
  font-size: 13px;
  color: var(--luka-muted);
}
footer button {
  border: 0;
  background: none;
  color: var(--luka-red);
  font-weight: 700;
  cursor: pointer;
}
.more {
  margin-top: 4px;
  padding: 12px;
  border-radius: 12px;
  background: var(--canvas);
  font-size: 13px;
  color: var(--luka-muted);
}
.more ul {
  margin: 8px 0 0;
  padding-left: 18px;
}
.compact .desc {
  -webkit-line-clamp: 2;
}
</style>