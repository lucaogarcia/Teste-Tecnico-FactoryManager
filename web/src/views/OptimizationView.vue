<template>
  <div class="view">
    <PageHeader :title="t('optimization.title')" />

    <div class="view-body">
      <div class="summary-cards">
        <div class="summary-card">
          <span class="summary-label">{{ t('nav.rawMaterials') }}</span>
          <span class="summary-value mono">{{ rawMaterialStore.items.length }}</span>
        </div>
        <div class="summary-card">
          <span class="summary-label">{{ t('nav.products') }}</span>
          <span class="summary-value mono">{{ productStore.items.length }}</span>
        </div>
      </div>

      <div class="run-section">
        <Button
          :label="t('optimization.run')"
          icon="pi pi-play"
          class="btn-accent run-btn"
          :loading="store.loading"
          @click="runOptimization"
        />
      </div>

      <p class="run-hint text-muted">
        {{ t('optimization.methodNote') }}
      </p>

      <div v-if="store.loading" class="loading-state">
        <ProgressSpinner />
        <p class="text-muted">{{ t('common.calculating') }}</p>
      </div>

      <template v-else-if="store.hasRun">
        <div v-if="store.results.length === 0" class="empty-results">
          <i class="pi pi-ban empty-icon" />
          <p>{{ t('optimization.noResults') }}</p>
        </div>

        <template v-else>
          <div class="revenue-highlight">
            <span class="revenue-label">{{ t('optimization.totalRevenue') }}</span>
            <span class="revenue-value mono text-accent">{{ displayRevenue }}</span>
          </div>

          <div class="result-list">
            <OptimizationResultCard
              v-for="r in store.results"
              :key="r.productId"
              :result="r"
            />
          </div>
        </template>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import Button from 'primevue/button'
import ProgressSpinner from 'primevue/progressspinner'
import PageHeader from '@/components/ui/PageHeader.vue'
import OptimizationResultCard from '@/components/optimization/OptimizationResultCard.vue'
import { useOptimizationStore } from '@/stores/optimizationStore'
import { useRawMaterialStore } from '@/stores/rawMaterialStore'
import { useProductStore } from '@/stores/productStore'
import { formatCurrency } from '@/types'

const { t } = useI18n()
const store = useOptimizationStore()
const rawMaterialStore = useRawMaterialStore()
const productStore = useProductStore()

const animatedRevenue = ref(0)

const totalRevenue = computed(() =>
  store.results.reduce((sum, r) => sum + r.totalRevenue, 0)
)

const displayRevenue = computed(() => formatCurrency(animatedRevenue.value))

onMounted(() => {
  rawMaterialStore.fetchAll()
  productStore.fetchAll()
})

async function runOptimization() {
  await store.optimize()
  animateRevenue()
}

function animateRevenue() {
  const target = totalRevenue.value
  const duration = 1000
  const steps = 40
  const increment = target / steps
  let current = 0
  animatedRevenue.value = 0

  const interval = setInterval(() => {
    current += increment
    if (current >= target) {
      animatedRevenue.value = target
      clearInterval(interval)
    } else {
      animatedRevenue.value = current
    }
  }, duration / steps)
}
</script>

<style scoped>
.view {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.view-body {
  flex: 1;
  padding: 24px 32px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.summary-cards {
  display: flex;
  gap: 16px;
}

.summary-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 8px;
  padding: 16px 24px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 140px;
}

.summary-label {
  font-size: 11px;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.06em;
  font-family: var(--font-mono);
}

.summary-value {
  font-size: 28px;
  font-weight: 500;
  color: var(--color-text);
}

.run-section {
  display: flex;
  justify-content: center;
  padding: 8px 0;
}

.run-hint {
  text-align: center;
  margin-top: -8px;
}

.run-btn {
  padding: 14px 40px;
  font-size: 16px;
  font-weight: 600;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 40px;
}

.empty-results {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 60px;
  color: var(--color-text-muted);
  border: 1px dashed var(--color-border);
  border-radius: 8px;
}

.empty-icon {
  font-size: 40px;
  opacity: 0.3;
}

.revenue-highlight {
  background: var(--color-surface);
  border: 2px solid var(--color-accent);
  border-radius: 10px;
  padding: 24px 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.revenue-label {
  font-size: 14px;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.06em;
  font-family: var(--font-mono);
}

.revenue-value {
  font-size: 36px;
  font-weight: 500;
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
</style>
