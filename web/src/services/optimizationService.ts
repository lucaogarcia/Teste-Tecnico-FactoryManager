import api from './api'
import type { OptimizationResult } from '@/types'

export const optimizationService = {
  optimize(): Promise<OptimizationResult[]> {
    return api.get<OptimizationResult[]>('/production/optimize').then(r => r.data)
  }
}
