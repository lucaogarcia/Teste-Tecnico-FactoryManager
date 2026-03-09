<template>
  <aside class="sidebar">
    <div class="sidebar-logo">
      <span class="logo-text">Factory<span class="logo-accent">Manager</span></span>
    </div>

    <nav class="sidebar-nav">
      <RouterLink to="/raw-materials" class="nav-link">
        <i class="pi pi-box" />
        <span>{{ t('nav.rawMaterials') }}</span>
      </RouterLink>
      <RouterLink to="/products" class="nav-link">
        <i class="pi pi-cog" />
        <span>{{ t('nav.products') }}</span>
      </RouterLink>
      <RouterLink to="/optimization" class="nav-link">
        <i class="pi pi-chart-bar" />
        <span>{{ t('nav.optimization') }}</span>
      </RouterLink>
    </nav>

    <div class="sidebar-footer">
      <div class="lang-group">
        <button
          v-for="lang in languages"
          :key="lang.code"
          class="lang-btn"
          :class="{ active: locale === lang.code }"
          @click="setLocale(lang.code)"
        >
          {{ lang.label }}
        </button>
      </div>
      <button class="logout-btn" @click="handleLogout">
        <i class="pi pi-sign-out" />
        <span>{{ t('auth.logout') }}</span>
      </button>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const { t, locale } = useI18n()
const router = useRouter()
const authStore = useAuthStore()

const languages = [
  { code: 'pt-BR', label: 'PT' },
  { code: 'en-US', label: 'EN' }
]

function setLocale(code: string) {
  locale.value = code
  localStorage.setItem('locale', code)
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.sidebar {
  width: 240px;
  min-width: 240px;
  background: var(--color-surface);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.sidebar-logo {
  padding: 24px 20px 20px;
  border-bottom: 1px solid var(--color-border);
}

.logo-text {
  font-family: var(--font-mono);
  font-size: 20px;
  font-weight: 500;
  color: var(--color-text);
  letter-spacing: -0.02em;
}

.logo-accent {
  color: var(--color-accent);
}

.sidebar-nav {
  flex: 1;
  padding: 12px 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  color: var(--color-text-muted);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  border-left: 3px solid transparent;
  transition: all 0.15s;
}

.nav-link:hover {
  color: var(--color-text);
  background: var(--color-surface-2);
}

.nav-link.router-link-active {
  color: var(--color-accent);
  border-left-color: var(--color-accent);
  background: rgba(245, 158, 11, 0.08);
}

.nav-link i {
  font-size: 16px;
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.lang-group {
  display: flex;
  gap: 8px;
}

.lang-btn {
  background: none;
  border: 1px solid var(--color-border);
  color: var(--color-text-muted);
  padding: 4px 10px;
  border-radius: 4px;
  cursor: pointer;
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 500;
  transition: all 0.15s;
}

.lang-btn:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
}

.lang-btn.active {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #0f1117;
}

.logout-btn {
  background: none;
  border: 1px solid var(--color-border);
  color: var(--color-text-muted);
  padding: 6px 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.15s;
  display: flex;
  align-items: center;
}

.logout-btn:hover {
  border-color: var(--color-danger);
  color: var(--color-danger);
}
</style>
