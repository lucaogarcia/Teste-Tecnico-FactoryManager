import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useProductStore } from '../productStore'
import { productService } from '@/services/productService'
import type { Product } from '@/types'

vi.mock('@/services/productService', () => ({
  productService: {
    findAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn()
  }
}))

const mockProductService = productService as {
  findAll: ReturnType<typeof vi.fn>
  create: ReturnType<typeof vi.fn>
  update: ReturnType<typeof vi.fn>
  delete: ReturnType<typeof vi.fn>
}

const mockProduct: Product = {
  id: 'p-uuid-1',
  code: 'P-01',
  name: 'Product 01',
  price: 100,
  compositions: []
}

beforeEach(() => {
  setActivePinia(createPinia())
  vi.clearAllMocks()
})

describe('productStore', () => {
  it('should initialize with empty list', () => {
    const store = useProductStore()
    expect(store.items).toEqual([])
  })

  it('should add product to list after create', async () => {
    mockProductService.create.mockResolvedValue(mockProduct)
    const store = useProductStore()
    await store.create({ code: 'P-01', name: 'Product 01', price: 100, compositions: [] })
    expect(store.items).toHaveLength(1)
    expect(store.items[0].code).toBe('P-01')
  })

  it('should remove product from list after delete', async () => {
    mockProductService.delete.mockResolvedValue(undefined)
    const store = useProductStore()
    store.items.push(mockProduct)
    await store.remove('p-uuid-1')
    expect(store.items).toHaveLength(0)
  })
})
