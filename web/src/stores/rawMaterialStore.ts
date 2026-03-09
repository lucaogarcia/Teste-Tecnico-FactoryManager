import { defineStore } from 'pinia'
import { ref } from 'vue'
import { rawMaterialService } from '@/services/rawMaterialService'
import type { RawMaterial, RawMaterialRequest } from '@/types'

export const useRawMaterialStore = defineStore('rawMaterial', () => {
  const items = ref<RawMaterial[]>([])
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try {
      items.value = await rawMaterialService.findAll()
    } finally {
      loading.value = false
    }
  }

  async function create(request: RawMaterialRequest) {
    const created = await rawMaterialService.create(request)
    items.value.push(created)
    return created
  }

  async function update(id: string, request: RawMaterialRequest) {
    const updated = await rawMaterialService.update(id, request)
    const index = items.value.findIndex(i => i.id === id)
    if (index !== -1) items.value[index] = updated
    return updated
  }

  async function remove(id: string) {
    await rawMaterialService.delete(id)
    items.value = items.value.filter(i => i.id !== id)
  }

  return { items, loading, fetchAll, create, update, remove }
})
