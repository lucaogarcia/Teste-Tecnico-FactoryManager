<template>
  <div class="result-card">
    <div class="card-header">
      <span class="product-code mono">{{ result.productCode }}</span>
      <span class="product-name">{{ result.productName }}</span>
    </div>
    <div class="card-metrics">
      <div class="metric">
        <span class="metric-label">{{ t('optimization.qty') }}</span>
        <span class="metric-value mono">{{ result.quantityToManufacture }}</span>
      </div>
      <div class="metric">
        <span class="metric-label">{{ t('optimization.unitValue') }}</span>
        <span class="metric-value mono">{{ formatCurrency(result.unitPrice) }}</span>
      </div>
      <div class="metric highlight">
        <span class="metric-label">{{ t('optimization.totalPerProduct') }}</span>
        <span class="metric-value mono text-accent">{{ formatCurrency(result.totalRevenue) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { formatCurrency } from '@/types'
import type { OptimizationResult } from '@/types'

defineProps<{
  result: OptimizationResult
}>()

const { t } = useI18n()
</script>

<style scoped>
.result-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 8px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.card-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 160px;
}

.product-code {
  font-size: 11px;
  color: var(--color-text-muted);
  letter-spacing: 0.06em;
}

.product-name {
  font-weight: 600;
  font-size: 15px;
  color: var(--color-text);
}

.card-metrics {
  display: flex;
  gap: 32px;
  flex: 1;
}

.metric {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.metric-label {
  font-size: 11px;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.06em;
  font-family: var(--font-mono);
}

.metric-value {
  font-size: 16px;
  font-weight: 500;
  color: var(--color-text);
}
</style>
