<template>
  <div class="composition-editor">
    <div v-if="rows.length === 0" class="empty-state">
      <span class="text-muted">{{ t('product.composition') }} — {{ t('common.noMaterialsAdded') }}</span>
    </div>

    <div v-for="(row, index) in rows" :key="index" class="composition-row">
      <Select
        v-model="row.rawMaterialId"
        :options="rawMaterialOptions"
        option-label="label"
        option-value="value"
        :placeholder="t('rawMaterial.name')"
        class="mp-select"
        @change="emitChange"
      />
      <InputNumber
        v-model="row.requiredQuantity"
        :min="0.001"
        :minFractionDigits="0"
        :maxFractionDigits="3"
        class="qty-input"
        @update:modelValue="emitChange"
      />
      <Button
        icon="pi pi-trash"
        severity="danger"
        text
        @click="removeRow(index)"
      />
    </div>

    <div v-if="showError" class="error-msg">
      {{ t('common.addAtLeastOne') }}
    </div>

    <Button
      :label="t('product.addMaterial')"
      icon="pi pi-plus"
      text
      class="add-btn"
      @click="addRow"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import Select from 'primevue/select'
import InputNumber from 'primevue/inputnumber'
import Button from 'primevue/button'
import { useRawMaterialStore } from '@/stores/rawMaterialStore'
import type { ProductCompositionRequest } from '@/types'

const props = defineProps<{
  modelValue: ProductCompositionRequest[]
  showError?: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: ProductCompositionRequest[]]
}>()

const { t } = useI18n()
const rawMaterialStore = useRawMaterialStore()

const rows = ref<ProductCompositionRequest[]>(props.modelValue.map(r => ({ ...r })))

const rawMaterialOptions = computed(() =>
  rawMaterialStore.items.map(rawMaterial => ({ label: `${rawMaterial.code} — ${rawMaterial.name}`, value: rawMaterial.id }))
)

watch(() => props.modelValue, (val) => {
  rows.value = val.map(r => ({ ...r }))
}, { deep: true })

function addRow() {
  rows.value.push({ rawMaterialId: '', requiredQuantity: 1 })
  emitChange()
}

function removeRow(index: number) {
  rows.value.splice(index, 1)
  emitChange()
}

function emitChange() {
  emit('update:modelValue', rows.value.map(r => ({ ...r })))
}
</script>

<style scoped>
.composition-editor {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
  max-width: 100%;
}

.empty-state {
  padding: 12px;
  border: 1px dashed var(--color-border);
  border-radius: 6px;
  text-align: center;
  font-size: 13px;
}

.composition-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 88px auto;
  align-items: center;
  gap: 8px;
  width: 100%;
  max-width: 100%;
}

.mp-select {
  width: 100%;
  min-width: 0;
}

.qty-input {
  width: 100%;
  min-width: 0;
}

.composition-row :deep(.p-select) {
  width: 100%;
  min-width: 0;
}

.composition-row :deep(.p-inputnumber) {
  width: 100%;
  min-width: 0;
}

.composition-row :deep(.p-inputnumber-input) {
  width: 100%;
  min-width: 0;
}

@media (max-width: 640px) {
  .composition-row {
    grid-template-columns: minmax(0, 1fr);
  }
}

.add-btn {
  color: var(--color-accent) !important;
  align-self: flex-start;
  margin-top: 4px;
}

.error-msg {
  color: var(--color-danger);
  font-size: 12px;
  margin-top: 4px;
}
</style>
