import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { setActivePinia, createPinia } from 'pinia'
import { createI18n } from 'vue-i18n'
import CompositionEditor from '../product/CompositionEditor.vue'
import ptBR from '@/i18n/locales/pt-BR.json'

vi.mock('@/stores/rawMaterialStore', () => ({
  useRawMaterialStore: () => ({
    items: [
      { id: 'mp-1', code: 'MP-01', name: 'Steel', stockQuantity: 100, unit: 'KILOGRAMS' }
    ]
  })
}))

const i18n = createI18n({ legacy: false, locale: 'pt-BR', messages: { 'pt-BR': ptBR } })

const stubs = {
  Select: {
    template: '<select><slot /></select>',
    props: ['modelValue', 'options', 'optionLabel', 'optionValue', 'placeholder']
  },
  InputNumber: {
    template: '<input type="number" />',
    props: ['modelValue', 'min', 'minFractionDigits', 'maxFractionDigits']
  },
  Button: {
    template: '<button @click="$emit(\'click\')"><slot /></button>',
    props: ['icon', 'label', 'text', 'severity'],
    emits: ['click']
  }
}

beforeEach(() => {
  setActivePinia(createPinia())
})

const mountEditor = (modelValue = []) =>
  mount(CompositionEditor, {
    props: { modelValue },
    global: { stubs, plugins: [createPinia(), i18n] }
  })

describe('CompositionEditor', () => {
  it('should render empty state with add button', () => {
    const wrapper = mountEditor()
    expect(wrapper.find('.empty-state').exists()).toBe(true)
    expect(wrapper.find('.add-btn').exists()).toBe(true)
  })

  it('should add a new composition row on button click', async () => {
    const wrapper = mountEditor()
    await wrapper.find('.add-btn').trigger('click')
    expect(wrapper.findAll('.composition-row')).toHaveLength(1)
  })

  it('should remove a composition row on remove click', async () => {
    const wrapper = mountEditor([{ rawMaterialId: 'mp-1', requiredQuantity: 5 }])
    expect(wrapper.findAll('.composition-row')).toHaveLength(1)
    await wrapper.find('.composition-row button').trigger('click')
    expect(wrapper.findAll('.composition-row')).toHaveLength(0)
  })

  it('should emit updated compositions on change', async () => {
    const wrapper = mountEditor()
    await wrapper.find('.add-btn').trigger('click')
    const emitted = wrapper.emitted('update:modelValue')
    expect(emitted).toBeTruthy()
    expect(emitted![emitted!.length - 1][0]).toHaveLength(1)
  })
})
