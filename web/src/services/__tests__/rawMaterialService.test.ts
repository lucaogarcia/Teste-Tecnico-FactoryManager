import { describe, it, expect, vi, beforeEach } from 'vitest'
import { rawMaterialService } from '../rawMaterialService'
import api from '../api'

vi.mock('../api', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

const mockApi = api as {
  get: ReturnType<typeof vi.fn>
  post: ReturnType<typeof vi.fn>
  put: ReturnType<typeof vi.fn>
  delete: ReturnType<typeof vi.fn>
}

beforeEach(() => vi.clearAllMocks())

describe('rawMaterialService', () => {
  it('should call correct endpoint on findAll', async () => {
    mockApi.get.mockResolvedValue({ data: [] })
    await rawMaterialService.findAll()
    expect(mockApi.get).toHaveBeenCalledWith('/raw-materials')
  })

  it('should call correct endpoint on create', async () => {
    const request = { code: 'MP-01', name: 'Steel', stockQuantity: 100, unit: 'KILOGRAMS' as const }
    mockApi.post.mockResolvedValue({ data: { id: '1', ...request } })
    await rawMaterialService.create(request)
    expect(mockApi.post).toHaveBeenCalledWith('/raw-materials', request)
  })

  it('should call correct endpoint on delete', async () => {
    mockApi.delete.mockResolvedValue({ data: undefined })
    await rawMaterialService.delete('abc-123')
    expect(mockApi.delete).toHaveBeenCalledWith('/raw-materials/abc-123')
  })
})
