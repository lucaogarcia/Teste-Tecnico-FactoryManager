<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <span class="logo-text">Factory<span class="logo-accent">Manager</span></span>
      </div>

      <div class="lang-switcher">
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

      <div class="tabs">
        <button class="tab" :class="{ active: mode === 'login' }" @click="switchMode('login')">{{ t('auth.signIn') }}</button>
        <button class="tab" :class="{ active: mode === 'register' }" @click="switchMode('register')">{{ t('auth.register') }}</button>
      </div>

      <p class="helper-text">{{ t('auth.firstAccessHint') }}</p>

      <form class="auth-form" @submit.prevent="handleSubmit">
        <div class="field">
          <label>{{ t('auth.username') }}</label>
          <InputText v-model="form.username" class="w-full" autocomplete="username" />
        </div>
        <div class="field">
          <label>{{ t('auth.password') }}</label>
          <InputText v-model="form.password" type="password" class="w-full" autocomplete="current-password" />
        </div>
        <div v-if="mode === 'register'" class="field">
          <label>{{ t('auth.confirmPassword') }}</label>
          <InputText v-model="form.confirmPassword" type="password" class="w-full" autocomplete="new-password" />
        </div>

        <div v-if="error" class="error-msg">{{ error }}</div>
        <div v-if="success" class="success-msg">{{ success }}</div>

        <Button
          type="submit"
          :label="mode === 'login' ? t('auth.signIn') : t('auth.createAccount')"
          class="btn-accent w-full"
          :loading="loading"
        />
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import { useAuthStore } from '@/stores/authStore'
import { authService } from '@/services/authService'

const { t, locale } = useI18n()

const languages = [
  { code: 'pt-BR', label: 'PT' },
  { code: 'en-US', label: 'EN' }
]

function setLocale(code: string) {
  locale.value = code
  localStorage.setItem('locale', code)
}
const router = useRouter()
const authStore = useAuthStore()

const mode = ref<'login' | 'register'>('login')
const form = ref({ username: '', password: '', confirmPassword: '' })
const loading = ref(false)
const error = ref('')
const success = ref('')

function switchMode(m: 'login' | 'register') {
  mode.value = m
  error.value = ''
  success.value = ''
  form.value = { username: '', password: '', confirmPassword: '' }
}

async function handleSubmit() {
  error.value = ''
  success.value = ''

  if (!form.value.username.trim() || !form.value.password.trim()) {
    error.value = t('auth.fieldRequired')
    return
  }

  if (mode.value === 'register') {
    if (form.value.password !== form.value.confirmPassword) {
      error.value = t('auth.passwordMismatch')
      return
    }
    loading.value = true
    try {
      await authService.register(form.value.username, form.value.password)
      success.value = t('auth.accountCreated')
      switchMode('login')
    } catch {
      error.value = t('auth.usernameInUse')
    } finally {
      loading.value = false
    }
    return
  }

  loading.value = true
  try {
    await authStore.login(form.value.username, form.value.password)
    router.push('/')
  } catch {
    error.value = t('auth.invalidCredentials')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100vw;
  height: 100vh;
  background: var(--color-bg);
}

.login-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 14px;
  padding: 40px;
  width: 380px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.login-header {
  text-align: center;
}

.logo-text {
  font-family: var(--font-mono);
  font-size: 24px;
  font-weight: 500;
  color: var(--color-text);
}

.logo-accent {
  color: var(--color-accent);
}

.lang-switcher {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.lang-btn {
  background: none;
  border: 1px solid var(--color-border);
  color: var(--color-text-muted);
  padding: 4px 12px;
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

.tabs {
  display: flex;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  overflow: hidden;
}

.tab {
  flex: 1;
  background: none;
  border: none;
  padding: 10px;
  color: var(--color-text-muted);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s;
}

.tab:hover {
  background: var(--color-surface-2);
  color: var(--color-text);
}

.tab.active {
  background: var(--color-accent);
  color: #0f1117;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.helper-text {
  font-size: 12px;
  color: var(--color-text-muted);
  line-height: 1.5;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.field label {
  font-size: 12px;
  font-weight: 500;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.06em;
  font-family: var(--font-mono);
}

.error-msg {
  color: var(--color-danger);
  font-size: 13px;
  text-align: center;
}

.success-msg {
  color: var(--color-success);
  font-size: 13px;
  text-align: center;
}

.w-full {
  width: 100%;
}
</style>
