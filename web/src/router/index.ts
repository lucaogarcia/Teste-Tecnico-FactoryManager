import { createRouter, createWebHistory } from 'vue-router'
import RawMaterialsView from '@/views/RawMaterialsView.vue'
import ProductsView from '@/views/ProductsView.vue'
import OptimizationView from '@/views/OptimizationView.vue'
import LoginView from '@/views/LoginView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/raw-materials' },
    { path: '/raw-materials', component: RawMaterialsView },
    { path: '/products', component: ProductsView },
    { path: '/optimization', component: OptimizationView },
    { path: '/login', component: LoginView, meta: { public: true } }
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('auth_token')
  if (!to.meta.public && !token) {
    return '/login'
  }
})

export default router
