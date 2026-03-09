<template>
  <div class="view">
    <PageHeader
      :title="t('product.title')"
      :action-label="t('product.new')"
      @action="openCreate"
    />

    <div class="view-body">
      <div v-if="store.loading" class="loading-state">
        <ProgressSpinner />
      </div>

      <div v-else-if="store.items.length === 0" class="empty-state">
        <i class="pi pi-cog empty-icon" />
        <p>{{ t('common.noProducts') }}</p>
      </div>

      <DataTable v-else :value="store.items" class="data-table">
        <Column field="code" :header="t('product.code')">
          <template #body="{ data }">
            <span class="mono">{{ data.code }}</span>
          </template>
        </Column>
        <Column field="name" :header="t('product.name')" />
        <Column field="price" :header="t('product.value')">
          <template #body="{ data }">
            <span class="mono">{{ formatCurrency(data.price) }}</span>
          </template>
        </Column>
        <Column :header="t('product.composition')">
          <template #body="{ data }">
            <span class="text-muted mono">{{ data.compositions.length }} {{ t('common.materials') }}</span>
          </template>
        </Column>
        <Column style="width: 100px">
          <template #body="{ data }">
            <div class="actions">
              <Button icon="pi pi-pencil" text @click="openEdit(data)" />
              <Button icon="pi pi-trash" text severity="danger" @click="confirmDelete(data)" />
            </div>
          </template>
        </Column>
      </DataTable>
    </div>

    <Dialog
      v-model:visible="dialogVisible"
      :header="editingItem ? t('common.edit') : t('product.new')"
      modal
      :style="{ width: '560px' }"
    >
      <ProductForm v-model="formData" />
      <template #footer>
        <Button :label="t('common.cancel')" text @click="dialogVisible = false" />
        <Button :label="t('common.save')" class="btn-accent" :loading="saving" @click="save" />
      </template>
    </Dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import ProgressSpinner from 'primevue/progressspinner'
import PageHeader from '@/components/ui/PageHeader.vue'
import ProductForm from '@/components/product/ProductForm.vue'
import { useProductStore } from '@/stores/productStore'
import { useRawMaterialStore } from '@/stores/rawMaterialStore'
import { formatCurrency } from '@/types'
import type { Product, ProductRequest } from '@/types'

const { t } = useI18n()
const store = useProductStore()
const rawMaterialStore = useRawMaterialStore()
const confirm = useConfirm()
const toast = useToast()

const dialogVisible = ref(false)
const saving = ref(false)
const editingItem = ref<Product | null>(null)

const emptyForm = (): ProductRequest => ({
  code: '',
  name: '',
  price: 0,
  compositions: []
})

const formData = ref<ProductRequest>(emptyForm())

onMounted(() => {
  store.fetchAll()
  rawMaterialStore.fetchAll()
})

function openCreate() {
  editingItem.value = null
  formData.value = emptyForm()
  dialogVisible.value = true
}

function openEdit(item: Product) {
  editingItem.value = item
  formData.value = {
    code: item.code,
    name: item.name,
    price: item.price,
    compositions: item.compositions.map(c => ({
      rawMaterialId: c.rawMaterialId,
      requiredQuantity: c.requiredQuantity
    }))
  }
  dialogVisible.value = true
}

async function save() {
  if (formData.value.compositions.length === 0) {
    toast.add({ severity: 'warn', summary: t('common.addAtLeastOne'), life: 3000 })
    return
  }
  saving.value = true
  try {
    if (editingItem.value) {
      await store.update(editingItem.value.id, formData.value)
    } else {
      await store.create(formData.value)
    }
    dialogVisible.value = false
    toast.add({ severity: 'success', summary: t('common.saved'), life: 3000 })
  } catch {
    toast.add({ severity: 'error', summary: t('common.saveError'), life: 3000 })
  } finally {
    saving.value = false
  }
}

function confirmDelete(item: Product) {
  confirm.require({
    message: t('common.deleteConfirm'),
    header: t('common.confirm'),
    icon: 'pi pi-exclamation-triangle',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await store.remove(item.id)
        toast.add({ severity: 'success', summary: t('common.deleted'), life: 3000 })
      } catch {
        toast.add({ severity: 'error', summary: t('common.deleteError'), life: 3000 })
      }
    }
  })
}
</script>

<style scoped>
.view {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.view-body {
  flex: 1;
  padding: 24px 32px;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  height: 300px;
  color: var(--color-text-muted);
}

.empty-icon {
  font-size: 40px;
  opacity: 0.3;
}

.actions {
  display: flex;
  gap: 4px;
}
</style>
