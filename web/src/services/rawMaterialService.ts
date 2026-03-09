import api from './api'
import type { RawMaterial, RawMaterialRequest } from '@/types'

export const rawMaterialService = {
  findAll(): Promise<RawMaterial[]> {
    return api.get<RawMaterial[]>('/raw-materials').then(r => r.data)
  },

  findById(id: string): Promise<RawMaterial> {
    return api.get<RawMaterial>(`/raw-materials/${id}`).then(r => r.data)
  },

  create(request: RawMaterialRequest): Promise<RawMaterial> {
    return api.post<RawMaterial>('/raw-materials', request).then(r => r.data)
  },

  update(id: string, request: RawMaterialRequest): Promise<RawMaterial> {
    return api.put<RawMaterial>(`/raw-materials/${id}`, request).then(r => r.data)
  },

  delete(id: string): Promise<void> {
    return api.delete(`/raw-materials/${id}`).then(() => undefined)
  }
}
