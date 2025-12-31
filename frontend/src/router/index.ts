import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'login',
      component: () => import('../views/LoginView.vue')
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterView.vue')
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('../views/HomeView.vue'),
      children: [
        {
          path: 'books',
          name: 'books',
          component: () => import('../views/BookListView.vue')
        },
        {
          path: 'borrow',
          name: 'borrow',
          component: () => import('../views/BorrowView.vue')
        },
        {
          path: 'records',
          name: 'records',
          component: () => import('../views/BorrowRecordsView.vue')
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('../views/ProfileView.vue')
        },
        {
          path: 'statistics',
          name: 'statistics',
          component: () => import('../views/StatisticsView.vue')
        }
      ]
    }
  ]
})

export default router
