<template>
  <header class="page-header">
    <h1 class="page-title">{{ title }}</h1>
    <Button
      v-if="actionLabel"
      :label="actionLabel"
      icon="pi pi-plus"
      class="btn-accent"
      @click="emit('action')"
    />
  </header>
</template>

<script setup lang="ts">
import Button from 'primevue/button'

defineProps<{
  title: string
  actionLabel?: string
}>()

const emit = defineEmits<{
  action: []
}>()
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 32px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-surface);
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text);
  letter-spacing: -0.01em;
}
</style>
