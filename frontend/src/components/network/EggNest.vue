<script setup lang="ts">
import ValueChainExperience from '@/components/valuechain/ValueChainExperience.vue'
import type { UserProfile } from '@/domain/models'

defineProps<{
  ownPercent: number
  ownReady: boolean
  learner?: boolean
  profile?: UserProfile | null
}>()

const emit = defineEmits<{ profile: [] }>()
</script>

<template>
  <ValueChainExperience :own-percent="ownPercent" :profile="profile ?? null" @profile="emit('profile')" />
</template>