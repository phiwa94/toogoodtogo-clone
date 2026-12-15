
import { createRouter, createWebHistory } from 'vue-router'
import { jwtDecode } from 'jwt-decode'
import { logout } from '@/services/auth'

import HomeView from '../views/HomeView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import OffersView from '../views/OffersView.vue'
import HelpView from '../views/HelpView.vue'
import ImprintView from '../views/ImprintView.vue'
import ProfileView from '../views/ProfileView.vue'
import ReservationsView from '../views/ReservationsView.vue'
import ScannerView from '../views/ScannerView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),

  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { guestOnly: true },
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView,
      meta: { guestOnly: true },
    },
    {
      path: '/offers',
      name: 'offers',
      component: OffersView,
    },
    {
      path: '/help',
      name: 'help',
      component: HelpView,
    },
    {
      path: '/imprint',
      name: 'imprint',
      component: ImprintView,
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView,
      meta: {
        requiresAuth: true,
        roles: ['ROLE_USER', 'ROLE_ADMIN'],
      },
    },
    {
      path: '/reservations',
      name: 'reservations',
      component: ReservationsView,
      meta: {
        requiresAuth: true,
        roles: ['ROLE_USER', 'ROLE_ADMIN'],
      },
    },
    {
      path: '/scanner',
      name: 'scanner',
      component: ScannerView,
      meta: {
        requiresAuth: true,
        roles: ['ROLE_ADMIN'],
      },
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/',
    },
  ],
})

router.beforeEach((to) => {
  const token = sessionStorage.getItem('token')
  let user = null

  if (token) {
    try {
      const decoded = jwtDecode(token)

      if (
        decoded.exp &&
        decoded.exp * 1000 > Date.now() &&
        decoded.sub &&
        ['ROLE_USER', 'ROLE_ADMIN'].includes(decoded.role)
      ) {
        user = decoded
      } else {
        logout()
      }
    } catch {
      logout()
    }
  }

  if (to.meta.requiresAuth && !user) {
    return { name: 'login' }
  }

  if (to.meta.guestOnly && user) {
    return { name: 'offers' }
  }

  if (to.meta.roles && !to.meta.roles.includes(user?.role)) {
    return { name: 'offers' }
  }

  return true
})

export default router
