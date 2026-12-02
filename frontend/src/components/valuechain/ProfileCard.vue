<script setup lang="ts">
import { computed } from 'vue'
import { FIELDS, visibleFields, type FieldKey, type VcPerson, type ViewerKey } from '@/domain/valuechain/model'
import { initials } from '@/domain/valuechain/model'

const props = defineProps<{
  person: VcPerson
  roleLabel: string
  viewer: ViewerKey
  requestSent?: boolean
}>()

const emit = defineEmits<{
  toggleShare: [field: FieldKey]
  contact: []
}>()

const visible = computed(() => visibleFields(props.person, props.viewer))
</script>

<template>
  <article class="card">
    <header>
      <span class="avatar">{{ initials(person.name) }}</span>
      <div>
        <strong>{{ person.name }}</strong>
        <p>Tient « {{ roleLabel }} » · {{ person.zone }}</p>
      </div>
    </header>
    <hr />
    <div v-for="[key, label] in FIELDS" :key="key" class="row">
      <span class="lbl">{{ label }}</span>
      <span class="val" :class="{ muted: viewer !== 'owner' && !visible[key] }">
        {{
          viewer === 'owner'
            ? person.contacts[key] || '—'
            : viewer === 'other'
              ? 'Réservé à la même zone'
              : visible[key] || 'Non partagé'
        }}
      </span>
      <template v-if="viewer === 'owner'">
        <label class="share">
          <input type="checkbox" :checked="person.shared.includes(key)" @change="emit('toggleShare', key)" />
          Partagé
        </label>
      </template>
    </div>
    <p v-if="person.knowsHow" class="knows">{{ person.knowsHow }}</p>
    <p v-if="viewer === 'owner'" class="hint">Tu choisis champ par champ ce que les membres de ta zone peuvent voir.</p>
    <p v-else-if="viewer === 'other'" class="hint">Ce profil n'est joignable que par les membres de la même zone.</p>
    <template v-else>
      <p v-if="!Object.keys(visible).length" class="hint">{{ person.name }} n'a rien partagé pour le moment.</p>
      <div v-else class="cta-row">
        <p class="hint">
          {{ requestSent ? `Demande envoyée à ${person.name}.` : `Tu peux contacter ${person.name} directement.` }}
        </p>
        <button type="button" :disabled="requestSent" @click="emit('contact')">
          {{ requestSent ? 'Demande envoyée' : `Contacter ${person.name}` }}
        </button>
      </div>
    </template>
  </article>
</template>

<style scoped>
.card {
  background: #fff;
  border: 1px solid var(--k-rose);
  border-radius: 12px;
  padding: 16px;
  color: var(--k-ink);
  display: grid;
  gap: 8px;
}
header {
  display: flex;
  gap: 12px;
  align-items: center;
}
.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: var(--k-blush);
  border: 2px solid var(--k-deep);
  display: grid;
  place-items: center;
  font-weight: 600;
}
header p {
  margin: 0;
  font-size: 13px;
  color: var(--k-ink-soft);
}
hr {
  border: 0;
  border-top: 1px solid var(--k-rose);
}
.row {
  display: flex;
  gap: 12px;
  align-items: center;
  font-size: 13px;
}
.lbl {
  width: 80px;
  color: var(--k-ink-soft);
}
.val {
  flex: 1;
}
.val.muted {
  opacity: 0.45;
}
.share {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--k-ink-soft);
}
.knows {
  margin: 0;
  font-size: 14px;
  line-height: 1.45;
}
.hint {
  margin: 0;
  font-size: 13px;
  color: var(--k-ink-soft);
}
.cta-row {
  display: flex;
  gap: 12px;
  align-items: center;
}
button {
  border: 0;
  background: var(--k-deep);
  color: #fff;
  padding: 10px 14px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
}
button:disabled {
  opacity: 0.6;
  cursor: default;
}
</style>