
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/services/api'
import ErrorModal from '@/components/ErrorModal.vue'

const router = useRouter()

const firstName = ref('')
const lastName = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const showPassword = ref(false)
const errorMessage = ref('')
const loading = ref(false)

async function handleRegister() {
  errorMessage.value = ''

  if (
    !firstName.value.trim() ||
    !lastName.value.trim() ||
    !email.value.trim() ||
    !password.value ||
    !confirmPassword.value
  ) {
    errorMessage.value = 'Please fill in all fields.'
    return
  }

  if (firstName.value.length > 100 || lastName.value.length > 100) {
    errorMessage.value = 'Names cannot exceed 100 characters.'
    return
  }

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value.trim())) {
    errorMessage.value = 'Please enter a valid email address.'
    return
  }

  if (password.value.length < 8) {
    errorMessage.value = 'Password must contain at least 8 characters.'
    return
  }

  if (new TextEncoder().encode(password.value).length > 72) {
    errorMessage.value = 'Password is too long.'
    return
  }

  if (password.value !== confirmPassword.value) {
    errorMessage.value = 'Passwords do not match.'
    return
  }

  loading.value = true

  try {
    await register({
      firstName: firstName.value.trim(),
      lastName: lastName.value.trim(),
      email: email.value.trim(),
      password: password.value,
    })

    router.push('/login')
  } catch (error) {
    errorMessage.value = error.message || 'Registration failed. Please try again.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="register-page">
    <div class="register-image">
      <div class="image-content">
        <h1>Good food.<br />Better future.</h1>
        <p>Join our community and help fight food waste.</p>
      </div>
    </div>

    <div class="register-section">
      <div class="register-form-container">
        <span class="eyebrow">JOIN THE MOVEMENT</span>
        <h1>Create an account</h1>
        <p class="subtitle">
          Save delicious food and make a difference.
        </p>

        <form novalidate @submit.prevent="handleRegister">
          <div class="name-row">
            <div class="form-group">
              <label for="firstName">First name</label>
              <input
                id="firstName"
                v-model="firstName"
                type="text"
                placeholder="First name"
                autocomplete="given-name"
              />
            </div>

            <div class="form-group">
              <label for="lastName">Last name</label>
              <input
                id="lastName"
                v-model="lastName"
                type="text"
                placeholder="Last name"
                autocomplete="family-name"
              />
            </div>
          </div>

          <div class="form-group">
            <label for="email">Email address</label>
            <input
              id="email"
              v-model="email"
              type="email"
              placeholder="Enter your email"
              autocomplete="email"
            />
          </div>

          <div class="form-group">
            <label for="password">Password</label>

            <div class="password-wrapper">
              <input
                id="password"
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="Create a password"
                autocomplete="new-password"
              />

              <button
                type="button"
                class="show-password"
                @click="showPassword = !showPassword"
              >
                {{ showPassword ? 'Hide' : 'Show' }}
              </button>
            </div>

            <small>At least 8 characters.</small>
          </div>

          <div class="form-group">
            <label for="confirmPassword">Confirm password</label>
            <input
              id="confirmPassword"
              v-model="confirmPassword"
              :type="showPassword ? 'text' : 'password'"
              placeholder="Repeat your password"
              autocomplete="new-password"
            />
          </div>

          <button
            type="submit"
            class="register-button"
            :disabled="loading"
          >
            {{ loading ? 'Creating account...' : 'Create account' }}
          </button>
        </form>

        <p class="login-link">
          Already have an account?
          <RouterLink to="/login">Log in</RouterLink>
        </p>
      </div>
    </div>

    <ErrorModal
      :message="errorMessage"
      @close="errorMessage = ''"
    />
  </main>
</template>

<style scoped>
.register-page {
  display: grid;
  grid-template-columns: 1fr 1fr;
  min-height: calc(100vh - 80px);
  background: #fff;
}

.register-image {
  background:
    linear-gradient(rgba(0, 60, 55, 0.55), rgba(0, 60, 55, 0.75)),
    url('/hero-food.jpg') center / cover no-repeat;
  display: flex;
  align-items: flex-end;
  padding: 60px;
  color: white;
}

.image-content h1 {
  font-size: clamp(36px, 5vw, 58px);
  line-height: 1.1;
  margin-bottom: 20px;
}

.image-content p {
  font-size: 18px;
}

.register-section {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 45px 30px;
}

.register-form-container {
  width: 100%;
  max-width: 440px;
}

.eyebrow {
  color: #005c5d;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
}

.register-form-container h1 {
  color: #005c5d;
  font-size: 36px;
  margin: 12px 0;
}

.subtitle {
  color: #666;
  margin-bottom: 28px;
}

.name-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.form-group {
  margin-bottom: 18px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 7px;
}

.form-group input {
  width: 100%;
  box-sizing: border-box;
  padding: 13px;
  border: 1px solid #d5d5d5;
  border-radius: 8px;
  font-size: 14px;
  background: white;
  color: #222;
}

.form-group input:focus {
  outline: 2px solid #005c5d;
  border-color: #005c5d;
}

.password-wrapper {
  position: relative;
}

.password-wrapper input {
  padding-right: 65px;
}

.show-password {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  border: none;
  background: transparent;
  color: #005c5d;
  font-weight: 600;
  cursor: pointer;
}

.form-group small {
  display: block;
  color: #777;
  margin-top: 6px;
}

.register-button {
  width: 100%;
  padding: 15px;
  background: #005c5d;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
}

.register-button:hover {
  background: #004748;
}

.register-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.login-link {
  text-align: center;
  margin-top: 22px;
  color: #666;
}

.login-link a {
  color: #005c5d;
  font-weight: 700;
  text-decoration: none;
}

@media (max-width: 768px) {
  .register-page {
    grid-template-columns: 1fr;
  }

  .register-image {
    display: none;
  }

  .register-section {
    padding: 35px 20px;
  }
}

@media (max-width: 400px) {
  .name-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
