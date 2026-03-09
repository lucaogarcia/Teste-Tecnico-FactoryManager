<template>
  <div class="form-grid">
    <div class="field">
      <label>{{ t('rawMaterial.code') }}</label>
      <InputText v-model="form.code" class="w-full" />
    </div>
    <div class="field">
      <label>{{ t('rawMaterial.name') }}</label>
      <InputText v-model="form.name" class="w-full" />
    </div>
    <div class="field">
      <label>{{ t('rawMaterial.stock') }}</label>
      <InputNumber v-model="form.stockQuantity" :min="0" :minFractionDigits="0" :maxFractionDigits="3" class="w-full" />
    </div>
    <div class="field">
      <label>{{ t('rawMaterial.unit') }}</label>
      <Select
        v-model="form.unit"
        :options="unitOptions"
        option-label="label"
        option-value="value"
        class="w-full"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, watch, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Select from 'primevue/select'
import type { RawMaterialRequest, UnitType } from '@/types'

const props = defineProps<{
  modelValue: RawMaterialRequest
}>()

const emit = defineEmits<{
  'update:modelValue': [value: RawMaterialRequest]
}>()

const { t } = useI18n()

const unitOptions = computed(() => [
  { label: t('unit.GRAMS'), value: 'GRAMS' as UnitType },
  { label: t('unit.KILOGRAMS'), value: 'KILOGRAMS' as UnitType },
  { label: t('unit.MILLILITERS'), value: 'MILLILITERS' as UnitType },
  { label: t('unit.LITERS'), value: 'LITERS' as UnitType },
  { label: t('unit.UNITS'), value: 'UNITS' as UnitType }
])

const form = reactive<RawMaterialRequest>({ ...props.modelValue })

watch(form, (val) => emit('update:modelValue', { ...val }), { deep: true })
watch(() => props.modelValue, (val) => Object.assign(form, val), { deep: true })
</script>

<style scoped>
.form-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.field label {
  font-size: 12px;
  font-weight: 500;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.06em;
  font-family: var(--font-mono);
}

.w-full {
  width: 100%;
}
</style>
