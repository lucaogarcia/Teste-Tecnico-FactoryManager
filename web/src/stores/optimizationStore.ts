import { defineStore } from 'pinia'
import { ref } from 'vue'
import { optimizationService } from '@/services/optimizationService'
import type { OptimizationResult } from '@/types'

export const useOptimizationStore = defineStore('optimization', () => {
  const results = ref<OptimizationResult[]>([])
  const loading = ref(false)
  const hasRun = ref(false)

  async function optimize() {
    loading.value = true
    try {
      results.value = await optimizationService.optimize()
      hasRun.value = true
    } finally {
      loading.value = false
    }
  }

  return { results, loading, hasRun, optimize }
})
