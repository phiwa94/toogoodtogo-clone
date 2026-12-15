
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/services/api'
import { setToken } from '@/services/auth'
import ErrorModal from '@/components/ErrorModal.vue'

const router = useRouter()

const email = ref('')
const password = ref('')
const showPassword = ref(false)
const errorMessage = ref('')
const loading = ref(false)

async function handleLogin() {
  errorMessage.value = ''

  if (!email.value.trim() || !password.value) {
    errorMessage.value = 'Please fill in all fields.'
    return
  }

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) {
    errorMessage.value = 'Please enter a valid email address.'
    return
  }

  loading.value = true

  try {
    const response = await login(email.value, password.value)

    if (!response.token) {
      throw new Error('No authentication token received.')
    }

    setToken(response.token)

    router.push('/offers')
  } catch (error) {
    errorMessage.value =
      error.message === 'Request failed (401)'
        ? 'Invalid email or password.'
        : error.message || 'Login failed. Please try again.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="login-page">
    <div class="login-visual">
      <div class="visual-content">
        <span>JOIN THE MOVEMENT</span>

        <h1>Good food.<br />Better future.</h1>

        <p>
          Together, we can make a difference.
          Save delicious food and help fight food waste.
        </p>
      </div>
    </div>

    <div class="login-section">
      <div class="login-form">
        <span class="eyebrow">WELCOME BACK</span>

        <h2>Log in</h2>

        <p class="subtitle">
          Let's save some good food today.
        </p>

        <form @submit.prevent="handleLogin" novalidate>
          <div class="form-group">
            <label for="email">Email address</label>

            <input
              id="email"
              v-model.trim="email"
              type="email"
              placeholder="Enter your email"
              autocomplete="email"
              required
            />
          </div>

          <div class="form-group">
            <label for="password">Password</label>

            <div class="password-wrapper">
              <input
                id="password"
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="Enter your password"
                autocomplete="current-password"
                required
              />

              <button
                type="button"
                class="toggle-password"
                @click="showPassword = !showPassword"
              >
                {{ showPassword ? 'Hide' : 'Show' }}
              </button>
            </div>
          </div>

          <button
            type="submit"
            class="login-button"
            :disabled="loading"
          >
            {{ loading ? 'Logging in...' : 'Log in' }}
          </button>
        </form>

        <p class="register-link">
          Don't have an account?
          <RouterLink to="/register">
            Sign up
          </RouterLink>
        </p>
      </div>
    </div>

    <ErrorModal
      :message="errorMessage"
      @close="errorMessage = ''"
    />
  </section>
</template>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: 1fr 1fr;
  min-height: calc(100vh - 90px);
}

.login-visual {
  background:
    linear-gradient(
      0deg,
      rgba(0, 60, 61, 0.9),
      rgba(0, 60, 61, 0.25)
    ),
    url('/hero-food.jpg') center / cover;

  color: white;
  display: flex;
  align-items: flex-end;
  padding: 70px 10%;
}

.visual-content span {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
}

.visual-content h1 {
  font-size: clamp(40px, 5vw, 72px);
  line-height: 1.1;
  font-weight: 900;
  margin: 20px 0;
}

.visual-content p {
  font-size: 17px;
  line-height: 1.7;
  max-width: 420px;
}

.login-section {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 32px;
  background: #faf9f5;
}

.login-form {
  width: 100%;
  max-width: 420px;
}

.eyebrow {
  color: #005c5d;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
}

.login-form h2 {
  font-size: 48px;
  color: #005c5d;
  margin: 12px 0;
}

.subtitle {
  color: #718078;
  margin-bottom: 36px;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.form-group input {
  width: 100%;
  padding: 16px;
  border: 1px solid #d5e0dc;
  border-radius: 12px;
  background: white;
  outline: none;
}

.form-group input:focus {
  border-color: #005c5d;
  box-shadow: 0 0 0 2px #005c5d20;
}

.password-wrapper {
  position: relative;
}

.password-wrapper input {
  padding-right: 75px;
}

.toggle-password {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #005c5d;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.login-button {
  width: 100%;
  background: #005c5d;
  color: white;
  border: none;
  border-radius: 40px;
  padding: 17px;
  font-weight: 700;
  margin-top: 8px;
  cursor: pointer;
}

.login-button:hover {
  background: #004748;
}

.login-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.register-link {
  text-align: center;
  font-size: 14px;
  color: #718078;
  margin-top: 28px;
}

.register-link a {
  color: #005c5d;
  font-weight: 700;
  margin-left: 5px;
  text-decoration: underline;
}

@media (max-width: 800px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-visual {
    min-height: 300px;
    padding: 40px 24px;
  }

  .login-section {
    padding: 48px 24px;
  }
}
</style>
