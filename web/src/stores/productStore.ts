import { defineStore } from 'pinia'
import { ref } from 'vue'
import { productService } from '@/services/productService'
import type { Product, ProductRequest } from '@/types'

export const useProductStore = defineStore('product', () => {
  const items = ref<Product[]>([])
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try {
      items.value = await productService.findAll()
    } finally {
      loading.value = false
    }
  }

  async function create(request: ProductRequest) {
    const created = await productService.create(request)
    items.value.push(created)
    return created
  }

  async function update(id: string, request: ProductRequest) {
    const updated = await productService.update(id, request)
    const index = items.value.findIndex(i => i.id === id)
    if (index !== -1) items.value[index] = updated
    return updated
  }

  async function remove(id: string) {
    await productService.delete(id)
    items.value = items.value.filter(i => i.id !== id)
  }

  return { items, loading, fetchAll, create, update, remove }
})
