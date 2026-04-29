import { createRouter, createWebHashHistory } from 'vue-router'
import Home from '@/views/home/index.vue'

const router = createRouter({
  history: createWebHashHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'Home',
      component: Home
    },
    {
      path: '/embed',
      name: 'Embed',
      component: () => import('@/views/embed/index.vue')
    }
  ]
})

export default router
