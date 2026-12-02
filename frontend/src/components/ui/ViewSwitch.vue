<script setup lang="ts">
defineProps<{
  nest: boolean
}>()

const emit = defineEmits<{
  change: [value: boolean]
}>()
</script>

<template>
  <div class="switch" role="tablist" aria-label="Vue d’accueil">
    <button type="button" role="tab" :aria-selected="!nest" :class="{ on: !nest }" @click="emit('change', false)">
      Radar
    </button>
    <button type="button" role="tab" :aria-selected="nest" :class="{ on: nest }" @click="emit('change', true)">
      Chaîne
    </button>
  </div>
</template>

<style scoped>
.switch {
  display: inline-grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px;
  padding: 4px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 999px;
  min-width: 240px;
}
button {
  height: 38px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: var(--luka-muted);
  font-weight: 700;
}
button.on {
  background: var(--luka-red);
  color: #fff;
}
</style>
