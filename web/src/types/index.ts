export type UnitType = 'GRAMS' | 'KILOGRAMS' | 'MILLILITERS' | 'LITERS' | 'UNITS'

export interface RawMaterial {
  id: string
  code: string
  name: string
  stockQuantity: number
  unit: UnitType
}

export interface RawMaterialRequest {
  code: string
  name: string
  stockQuantity: number
  unit: UnitType
}

export interface ProductCompositionDTO {
  rawMaterialId: string
  rawMaterialName: string
  rawMaterialUnit: UnitType
  requiredQuantity: number
}

export interface ProductCompositionRequest {
  rawMaterialId: string
  requiredQuantity: number
}

export interface Product {
  id: string
  code: string
  name: string
  price: number
  compositions: ProductCompositionDTO[]
}

export interface ProductRequest {
  code: string
  name: string
  price: number
  compositions: ProductCompositionRequest[]
}

export interface OptimizationResult {
  productId: string
  productCode: string
  productName: string
  unitPrice: number
  quantityToManufacture: number
  totalRevenue: number
}

export const UNIT_LABELS: Record<UnitType, string> = {
  GRAMS: 'g',
  KILOGRAMS: 'kg',
  MILLILITERS: 'ml',
  LITERS: 'L',
  UNITS: 'un'
}

export function formatCurrency(value: number): string {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
}

export function formatUnit(unit: UnitType): string {
  return UNIT_LABELS[unit] ?? unit
}
