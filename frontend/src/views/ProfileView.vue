
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { currentUser, logout } from '@/services/auth'
import { getUser, updateUser, deleteUser } from '@/services/api'
import ErrorModal from '@/components/ErrorModal.vue'

const router = useRouter()

const firstName = ref('')
const lastName = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')

const profile = ref(null)
const editing = ref(false)
const loading = ref(false)
const saving = ref(false)
const deleting = ref(false)
const showPassword = ref(false)
const showDeleteModal = ref(false)
const showSuccessModal = ref(false)
const errorMessage = ref('')

const userId = computed(() => currentUser.value?.id)

const role = computed(() =>
  currentUser.value?.role === 'ROLE_ADMIN'
    ? 'Administrator'
    : 'User'
)

const initials = computed(() =>
  `${profile.value?.firstName?.[0] || ''}${profile.value?.lastName?.[0] || ''}`.toUpperCase()
)

function fillForm(user) {
  firstName.value = user.firstName
  lastName.value = user.lastName
  email.value = user.email
  password.value = ''
  confirmPassword.value = ''
  showPassword.value = false
}

async function loadProfile() {
  if (!userId.value) {
    router.replace('/login')
    return
  }

  loading.value = true

  try {
    profile.value = await getUser(userId.value)
    fillForm(profile.value)
  } catch (error) {
    handleError(error)
  } finally {
    loading.value = false
  }
}

function handleError(error) {
  if (!currentUser.value) {
    router.replace('/login')
    return
  }

  errorMessage.value = error.message
}

function startEditing() {
  editing.value = true
}

function cancelEditing() {
  fillForm(profile.value)
  editing.value = false
}

async function saveProfile() {
  if (saving.value || !userId.value) return

  if (
    !firstName.value.trim() ||
    !lastName.value.trim() ||
    !email.value.trim() ||
    !password.value
  ) {
    errorMessage.value = 'Please fill in all required fields.'
    return
  }

  if (
    firstName.value.trim().length > 100 ||
    lastName.value.trim().length > 100
  ) {
    errorMessage.value = 'Names cannot exceed 100 characters.'
    return
  }

  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

  if (!emailPattern.test(email.value.trim())) {
    errorMessage.value = 'Please enter a valid email address.'
    return
  }

  if (password.value.length < 8) {
    errorMessage.value = 'Password must contain at least 8 characters.'
    return
  }

  if (new TextEncoder().encode(password.value).length > 72) {
    errorMessage.value = 'Password cannot exceed 72 bytes.'
    return
  }

  if (password.value !== confirmPassword.value) {
    errorMessage.value = 'Passwords do not match.'
    return
  }

  saving.value = true

  try {
    profile.value = await updateUser(userId.value, {
      firstName: firstName.value.trim(),
      lastName: lastName.value.trim(),
      email: email.value.trim(),
      password: password.value,
    })

    fillForm(profile.value)
    editing.value = false
    showSuccessModal.value = true
    logout()
  } catch (error) {
    handleError(error)
  } finally {
    saving.value = false
  }
}

function finishUpdate() {
  showSuccessModal.value = false
  router.replace('/login')
}

async function confirmDelete() {
  if (deleting.value || !userId.value) return

  deleting.value = true

  try {
    await deleteUser(userId.value)
    showDeleteModal.value = false
    logout()
    router.replace('/')
  } catch (error) {
    showDeleteModal.value = false
    handleError(error)
  } finally {
    deleting.value = false
  }
}

onMounted(loadProfile)
</script>

<template>
  <main class="profile-page">
    <section class="profile-hero">
      <h1>My Profile</h1>
      <p>Manage your account and personal information.</p>
    </section>

    <section class="profile-content">
      <p v-if="loading" class="loading-text">
        Loading your profile...
      </p>

      <template v-else-if="profile">
        <div class="profile-card">
          <div class="profile-header">
            <div class="avatar">
              {{ initials }}
            </div>

            <div class="profile-heading">
              <h2>
                {{ profile.firstName }} {{ profile.lastName }}
              </h2>
              <p>{{ profile.email }}</p>
              <span class="role-badge">{{ role }}</span>
            </div>

            <button
              v-if="!editing"
              class="outline-btn"
              @click="startEditing"
            >
              Edit profile
            </button>
          </div>

          <div class="section-divider"></div>

          <h3>Personal information</h3>

          <form @submit.prevent="saveProfile" novalidate>
            <div class="form-grid">
              <div class="form-group">
                <label for="firstName">First name</label>
                <input
                  id="firstName"
                  v-model="firstName"
                  :disabled="!editing || saving"
                  autocomplete="given-name"
                />
              </div>

              <div class="form-group">
                <label for="lastName">Last name</label>
                <input
                  id="lastName"
                  v-model="lastName"
                  :disabled="!editing || saving"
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
                :disabled="!editing || saving"
                autocomplete="email"
              />
            </div>

            <template v-if="editing">
              <div class="password-note">
                Enter your existing password to keep it,
                or enter a new password to change it.
              </div>

              <div class="form-group">
                <label for="password">Password</label>

                <div class="password-field">
                  <input
                    id="password"
                    v-model="password"
                    :type="showPassword ? 'text' : 'password'"
                    :disabled="saving"
                    placeholder="At least 8 characters"
                    autocomplete="new-password"
                  />

                  <button
                    type="button"
                    class="password-toggle"
                    @click="showPassword = !showPassword"
                  >
                    {{ showPassword ? 'Hide' : 'Show' }}
                  </button>
                </div>
              </div>

              <div class="form-group">
                <label for="confirmPassword">
                  Confirm password
                </label>

                <input
                  id="confirmPassword"
                  v-model="confirmPassword"
                  :type="showPassword ? 'text' : 'password'"
                  :disabled="saving"
                  placeholder="Repeat your password"
                  autocomplete="new-password"
                />
              </div>

              <div class="form-actions">
                <button
                  type="button"
                  class="outline-btn"
                  :disabled="saving"
                  @click="cancelEditing"
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  class="primary-btn"
                  :disabled="saving"
                >
                  {{ saving ? 'Saving...' : 'Save changes' }}
                </button>
              </div>
            </template>
          </form>
        </div>

        <div class="delete-card">
          <h3>Delete account</h3>

          <p>
            Permanently delete your account and all your
            reservations. This action cannot be undone.
          </p>

          <button
            class="delete-btn"
            :disabled="saving"
            @click="showDeleteModal = true"
          >
            Delete account
          </button>
        </div>
      </template>

      <div v-else class="profile-card">
        <p>Unable to load your profile.</p>

        <button class="outline-btn" @click="loadProfile">
          Try again
        </button>
      </div>
    </section>

    <Teleport to="body">
      <div
        v-if="showDeleteModal"
        class="modal-overlay"
        @click.self="!deleting && (showDeleteModal = false)"
      >
        <div
          class="confirmation-modal"
          role="dialog"
          aria-modal="true"
          aria-labelledby="delete-title"
        >
          <div class="warning-icon">!</div>

          <h2 id="delete-title">Delete your account?</h2>

          <p>
            Your account and reservations will be permanently
            deleted. This action cannot be undone.
          </p>

          <div class="modal-actions">
            <button
              class="outline-btn"
              :disabled="deleting"
              @click="showDeleteModal = false"
            >
              Cancel
            </button>

            <button
              class="danger-btn"
              :disabled="deleting"
              @click="confirmDelete"
            >
              {{ deleting ? 'Deleting...' : 'Delete account' }}
            </button>
          </div>
        </div>
      </div>

      <div v-if="showSuccessModal" class="modal-overlay">
        <div
          class="confirmation-modal"
          role="dialog"
          aria-modal="true"
          aria-labelledby="success-title"
        >
          <div class="success-icon">✓</div>

          <h2 id="success-title">Profile updated!</h2>

          <p>
            Your changes have been saved successfully.
            Please log in again to continue.
          </p>

          <button class="primary-btn" @click="finishUpdate">
            Log in
          </button>
        </div>
      </div>
    </Teleport>

    <ErrorModal
      :message="errorMessage"
      @close="errorMessage = ''"
    />
  </main>
</template>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f8f6;
  color: #173c36;
}

.profile-hero {
  background: #005c5d;
  color: white;
  text-align: center;
  padding: 55px 20px 85px;
}

.profile-hero h1 {
  font-size: 42px;
  margin: 0 0 12px;
  font-weight: 800;
}

.profile-hero p {
  margin: 0;
  font-size: 17px;
  opacity: 0.9;
}

.profile-content {
  max-width: 850px;
  margin: -35px auto 0;
  padding: 0 20px 60px;
  position: relative;
}

.profile-card,
.delete-card {
  background: white;
  border-radius: 20px;
  padding: 32px;
  box-shadow: 0 5px 25px rgba(0, 60, 55, 0.07);
  margin-bottom: 24px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.avatar {
  width: 76px;
  height: 76px;
  flex-shrink: 0;
  border-radius: 50%;
  background: #e2f1eb;
  color: #005c5d;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 27px;
  font-weight: 800;
}

.profile-heading {
  flex: 1;
  min-width: 180px;
  overflow-wrap: anywhere;
}

.profile-heading h2 {
  margin: 0 0 5px;
  font-size: 24px;
}

.profile-heading p {
  color: #65756f;
  margin: 0 0 10px;
}

.role-badge {
  display: inline-block;
  background: #e2f1eb;
  color: #005c5d;
  padding: 5px 13px;
  border-radius: 30px;
  font-size: 12px;
  font-weight: 700;
}

.section-divider {
  height: 1px;
  background: #e3ebe6;
  margin: 28px 0;
}

h3 {
  font-size: 21px;
  margin: 0 0 22px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 20px;
}

.form-group label {
  font-size: 14px;
  font-weight: 700;
}

.form-group input {
  width: 100%;
  box-sizing: border-box;
  padding: 14px 16px;
  border: 1px solid #cddbd4;
  border-radius: 10px;
  background: white;
  color: #173c36;
  font-size: 15px;
  font-family: inherit;
  outline: none;
}

.form-group input:focus {
  border-color: #005c5d;
  box-shadow: 0 0 0 3px rgba(0, 92, 93, 0.1);
}

.form-group input:disabled {
  background: #f5f8f6;
  color: #65756f;
}

.password-note {
  background: #eaf5ef;
  padding: 14px;
  border-radius: 10px;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 20px;
}

.password-field {
  position: relative;
}

.password-field input {
  padding-right: 75px;
}

.password-toggle {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  border: none;
  background: transparent;
  color: #005c5d;
  font-weight: 700;
  cursor: pointer;
}

.form-actions,
.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 24px;
}

.primary-btn,
.outline-btn,
.delete-btn,
.danger-btn {
  padding: 13px 25px;
  border-radius: 40px;
  font-family: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: background 0.2s;
}

.primary-btn {
  background: #005c5d;
  color: white;
  border: 1px solid #005c5d;
}

.primary-btn:hover {
  background: #004748;
}

.outline-btn {
  background: white;
  color: #005c5d;
  border: 1px solid #005c5d;
}

.outline-btn:hover {
  background: #e2f1eb;
}

.delete-card h3 {
  margin-bottom: 10px;
}

.delete-card p {
  color: #65756f;
  line-height: 1.6;
  margin-bottom: 22px;
}

.delete-btn {
  background: white;
  color: #b83b3b;
  border: 1px solid #b83b3b;
}

.delete-btn:hover {
  background: #fff0f0;
}

.danger-btn {
  background: #b83b3b;
  color: white;
  border: 1px solid #b83b3b;
}

.danger-btn:hover {
  background: #992e2e;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  z-index: 1000;
}

.confirmation-modal {
  background: white;
  width: 100%;
  max-width: 460px;
  max-height: 90vh;
  overflow-y: auto;
  border-radius: 22px;
  padding: 32px;
  text-align: center;
  color: #173c36;
}

.confirmation-modal h2 {
  margin: 16px 0;
}

.confirmation-modal p {
  color: #65756f;
  line-height: 1.6;
  margin-bottom: 24px;
}

.modal-actions {
  justify-content: center;
}

.warning-icon,
.success-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  font-weight: 800;
}

.warning-icon {
  background: #fff0f0;
  color: #b83b3b;
}

.success-icon {
  background: #e2f1eb;
  color: #005c5d;
}

.loading-text {
  background: white;
  border-radius: 16px;
  padding: 35px;
  text-align: center;
}

@media (max-width: 600px) {
  .profile-hero h1 {
    font-size: 32px;
  }

  .profile-card,
  .delete-card {
    padding: 22px;
  }

  .form-grid {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .form-actions button {
    flex: 1;
  }

  .profile-header {
    gap: 14px;
  }
}
</style>
