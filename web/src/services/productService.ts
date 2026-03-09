import api from './api'
import type { Product, ProductRequest } from '@/types'

export const productService = {
  findAll(): Promise<Product[]> {
    return api.get<Product[]>('/products').then(r => r.data)
  },

  findById(id: string): Promise<Product> {
    return api.get<Product>(`/products/${id}`).then(r => r.data)
  },

  create(request: ProductRequest): Promise<Product> {
    return api.post<Product>('/products', request).then(r => r.data)
  },

  update(id: string, request: ProductRequest): Promise<Product> {
    return api.put<Product>(`/products/${id}`, request).then(r => r.data)
  },

  delete(id: string): Promise<void> {
    return api.delete(`/products/${id}`).then(() => undefined)
  }
}
