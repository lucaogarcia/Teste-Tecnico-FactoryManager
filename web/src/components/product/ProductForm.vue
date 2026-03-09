<template>
  <div class="form-grid">
    <div class="field">
      <label>{{ t('product.code') }}</label>
      <InputText v-model="form.code" class="w-full" />
    </div>
    <div class="field">
      <label>{{ t('product.name') }}</label>
      <InputText v-model="form.name" class="w-full" />
    </div>
    <div class="field">
      <label>{{ t('product.value') }}</label>
      <InputNumber
        v-model="form.price"
        :min="0.01"
        :minFractionDigits="2"
        :maxFractionDigits="2"
        class="w-full"
      />
    </div>
    <div class="field">
      <label>{{ t('product.composition') }}</label>
      <CompositionEditor
        v-model="form.compositions"
        :show-error="compositionError"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import CompositionEditor from './CompositionEditor.vue'
import type { ProductRequest } from '@/types'

const props = defineProps<{
  modelValue: ProductRequest
}>()

const emit = defineEmits<{
  'update:modelValue': [value: ProductRequest]
}>()

const { t } = useI18n()

const compositionError = ref(false)
const form = reactive<ProductRequest>({ ...props.modelValue, compositions: [...props.modelValue.compositions] })

watch(form, (val) => {
  compositionError.value = val.compositions.length === 0
  emit('update:modelValue', { ...val, compositions: [...val.compositions] })
}, { deep: true })

watch(() => props.modelValue, (val) => {
  Object.assign(form, { ...val, compositions: [...val.compositions] })
}, { deep: true })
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
