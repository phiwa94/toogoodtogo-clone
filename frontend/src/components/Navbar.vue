
<script setup>
defineOptions({
  name: 'AppNavbar',
})
import { useRouter } from 'vue-router'
import {
  isAuthenticated,
  isAdmin,
  logout,
} from '@/services/auth'

const router = useRouter()

function handleLogout() {
  logout()
  router.push('/login')
}
</script>

<template>
  <header class="navbar">
    <div class="nav-container">
      <nav class="nav-links">
        <RouterLink to="/">Home</RouterLink>
        <RouterLink to="/offers">Food nearby</RouterLink>
        <RouterLink to="/help">Help</RouterLink>

        <RouterLink v-if="isAuthenticated" to="/reservations">
          My Reservations
        </RouterLink>

        <RouterLink v-if="isAdmin" to="/scanner">
          QR Scanner
        </RouterLink>
      </nav>

      <RouterLink to="/" class="logo">
        <svg viewBox="0 0 64 48" width="52" height="42">
          <g fill="none" stroke="currentColor" stroke-width="2.5">
            <ellipse
              cx="22"
              cy="24"
              rx="10"
              ry="19"
              transform="rotate(-35 22 24)"
            />
            <ellipse cx="32" cy="20" rx="10" ry="19" />
            <ellipse
              cx="42"
              cy="24"
              rx="10"
              ry="19"
              transform="rotate(35 42 24)"
            />
          </g>
        </svg>
        <span>TOO GOOD TO GO</span>
      </RouterLink>

      <div class="nav-actions">
        <RouterLink to="/imprint">Imprint</RouterLink>

        <template v-if="!isAuthenticated">
          <RouterLink to="/login">Log in</RouterLink>

          <RouterLink to="/register" class="register-btn">
            Sign up
          </RouterLink>
        </template>

        <template v-else>
          <RouterLink to="/profile">
            My Profile
          </RouterLink>

          <button
            type="button"
            class="register-btn logout-btn"
            @click="handleLogout"
          >
            Log out
          </button>
        </template>
      </div>
    </div>
  </header>
</template>

<style scoped>
.navbar {
  background: #005c5d;
  color: white;
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-container {
  width: 100%;
  padding: 18px 32px;
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  gap: 24px;
}

.nav-links,
.nav-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 24px;
}

.nav-actions {
  justify-content: flex-end;
}

.nav-links a,
.nav-actions a {
  font-size: 15px;
  font-weight: 500;
  color: white;
  text-decoration: none;
  white-space: nowrap;
}

.nav-links a:hover,
.nav-actions a:hover {
  text-decoration: underline;
}

.logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: white;
}

.logo span {
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1px;
  white-space: nowrap;
}

.nav-actions .register-btn {
  background: white;
  color: #005c5d;
  border-radius: 40px;
  padding: 13px 25px;
  font-weight: 700;
}

.nav-actions .register-btn:hover {
  background: #e2f1eb;
}

.logout-btn {
  border: none;
  cursor: pointer;
  font-size: 15px;
  font-family: inherit;
  white-space: nowrap;
}

@media (max-width: 1050px) {
  .nav-container {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    padding: 16px;
  }

  .logo {
    order: -1;
    width: 100%;
  }

  .nav-links,
  .nav-actions {
    justify-content: center;
    flex-wrap: wrap;
    gap: 16px;
  }
}
</style>
