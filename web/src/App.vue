<template>
  <template v-if="isAuthPage">
    <RouterView />
  </template>
  <template v-else>
    <AppSidebar />
    <main class="main-content">
      <RouterView />
    </main>
  </template>
  <Toast />
  <ConfirmDialog />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Toast from 'primevue/toast'
import ConfirmDialog from 'primevue/confirmdialog'
import AppSidebar from '@/components/ui/AppSidebar.vue'

const route = useRoute()
const isAuthPage = computed(() => route.meta.public === true)
</script>

<style scoped>
.main-content {
  flex: 1;
  overflow-y: auto;
  background: var(--color-bg);
}
</style>
