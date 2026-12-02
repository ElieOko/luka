<script setup lang="ts">
import { Icon } from '@iconify/vue'

defineProps<{
  icon: string
  size?: number
}>()
</script>

<template>
  <Icon :icon="icon" :width="size ?? 22" :height="size ?? 22" class="luka-icon" aria-hidden="true" />
</template>

<style scoped>
.luka-icon {
  display: block;
  flex-shrink: 0;
}
</style>