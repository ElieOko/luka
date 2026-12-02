<script setup lang="ts">
import { infiniteTimeline } from '@/domain/chainTimeline'
import { CHAIN_ROLE_META } from '@/domain/valueChain'

const events = infiniteTimeline()
</script>

<template>
  <div class="strip">
    <p class="label">Timeline infinie</p>
    <div class="track">
      <article v-for="event in events" :key="event.id">
        <strong>{{ event.title }}</strong>
        <span>{{ event.detail }}</span>
        <small>{{ CHAIN_ROLE_META[event.role].title }}</small>
      </article>
    </div>
  </div>
</template>

<style scoped>
.strip {
  margin-top: 14px;
}
.label {
  margin: 0 0 8px;
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-weight: 800;
  color: var(--luka-red);
}
.track {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 6px;
  mask-image: linear-gradient(90deg, transparent, #000 8%, #000 92%, transparent);
  animation: drift 40s linear infinite;
}
.track article {
  min-width: 150px;
  padding: 12px 14px;
  border-radius: 14px;
  background: linear-gradient(135deg, #fff5f5, #fff);
  border: 1px solid var(--line);
  display: grid;
  gap: 4px;
  transform: skewX(-4deg);
}
.track span,
.track small {
  color: var(--luka-muted);
  font-size: 12px;
}
@keyframes drift {
  from {
    transform: translateX(0);
  }
  to {
    transform: translateX(-48%);
  }
}
</style>