
<script setup>
import { ref } from 'vue'
import { QrcodeStream, QrcodeCapture } from 'vue-qrcode-reader'
import {
  getReservation,
  updateReservationStatus,
  getOffers,
  getStores,
} from '@/services/api'
import { isAdmin } from '@/services/auth'
import ErrorModal from '@/components/ErrorModal.vue'

const cameraActive = ref(false)
const cameraError = ref('')
const loading = ref(false)
const confirming = ref(false)
const reservation = ref(null)
const offer = ref(null)
const store = ref(null)
const manualId = ref('')
const errorMessage = ref('')
const success = ref(false)

function onDetect(codes) {
  if (codes.length > 0) {
    findReservation(codes[0].rawValue)
  }
}

function onCameraError() {
  cameraActive.value = false
  cameraError.value =
    'Camera unavailable. Upload a QR image or enter the reservation ID.'
}

async function findReservation(value) {
  if (loading.value || confirming.value || !isAdmin.value) return

  const id = String(value).trim()

  cameraActive.value = false
  reservation.value = null
  offer.value = null
  store.value = null
  success.value = false

  const uuidPattern =
    /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

  if (!uuidPattern.test(id)) {
    errorMessage.value = 'Invalid reservation QR code.'
    return
  }

  loading.value = true

  try {
    const [data, offers, stores] = await Promise.all([
      getReservation(id),
      getOffers(),
      getStores(),
    ])

    reservation.value = data

    offer.value = offers.find(
      item => item.id === data.offerId
    )

    store.value = stores.find(
      item => item.id === offer.value?.storeId
    )
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    loading.value = false
  }
}

async function confirmPickup() {
  if (
    !isAdmin.value ||
    !reservation.value ||
    reservation.value.status !== 'RESERVED' ||
    confirming.value
  ) return

  confirming.value = true

  try {
    await updateReservationStatus(
      reservation.value.id,
      'PICKED_UP'
    )

    reservation.value = {
      ...reservation.value,
      status: 'PICKED_UP',
    }

    success.value = true
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    confirming.value = false
  }
}

function resetScanner() {
  reservation.value = null
  offer.value = null
  store.value = null
  manualId.value = ''
  success.value = false
  cameraError.value = ''
  cameraActive.value = false
}

function startCamera() {
  resetScanner()
  cameraActive.value = true
}
</script>

<template>
  <section class="page-header">
    <span class="eyebrow">QUICK AND EASY PICKUP</span>

    <h1>QR Scanner</h1>

    <p>Scan a customer's QR code to confirm their pickup.</p>
  </section>

  <section class="scanner-section">
    <div v-if="!reservation && !success" class="scanner-card">
      <div class="scanner-icon">⌗</div>

      <h2>Scan pickup QR code</h2>

      <p class="subtitle">
        Use your camera or upload an image of the customer's QR code.
      </p>

      <div v-if="cameraActive" class="camera-wrapper">
        <QrcodeStream
          @detect="onDetect"
          @error="onCameraError"
        />

        <button
          class="outline-button full-width"
          @click="cameraActive = false"
        >
          Stop camera
        </button>
      </div>

      <button
        v-else
        class="primary-button full-width"
        :disabled="loading"
        @click="startCamera"
      >
        Open camera
      </button>

      <p v-if="cameraError" class="camera-error">
        {{ cameraError }}
      </p>

      <div class="upload-section">
        <label class="upload-label">
          Upload QR code image
          <QrcodeCapture
            :disabled="loading"
            @detect="onDetect"
          />
        </label>
      </div>

      <div class="separator">
        <span>OR</span>
      </div>

      <form @submit.prevent="findReservation(manualId)">
        <label for="reservation-id">
          Reservation ID
        </label>

        <input
          id="reservation-id"
          v-model="manualId"
          placeholder="Enter reservation ID"
          :disabled="loading"
          required
        />

        <button
          class="outline-button full-width"
          :disabled="loading"
          type="submit"
        >
          {{ loading ? 'Searching...' : 'Find reservation' }}
        </button>
      </form>
    </div>

    <div v-if="reservation && !success" class="scanner-card">
      <span class="eyebrow dark">RESERVATION FOUND</span>

      <h2>{{ offer?.title || 'Surprise Bag' }}</h2>

      <p class="subtitle">
        {{ store?.name || 'Store' }}
      </p>

      <div class="reservation-details">
        <p>
          <strong>Reservation ID</strong>
          <span>{{ reservation.id }}</span>
        </p>

        <p>
          <strong>Quantity</strong>
          <span>{{ reservation.quantity }} bag(s)</span>
        </p>

        <p>
          <strong>Status</strong>
          <span class="status">
            {{ reservation.status.replace('_', ' ') }}
          </span>
        </p>
      </div>

      <template v-if="reservation.status === 'RESERVED'">
        <p class="subtitle">
          Confirm only after the customer has collected their bags.
        </p>

        <button
          class="primary-button full-width"
          :disabled="confirming"
          @click="confirmPickup"
        >
          {{ confirming ? 'Confirming...' : 'Confirm pickup' }}
        </button>
      </template>

      <p v-else class="warning">
        This reservation cannot be picked up.
        It has already been collected or cancelled.
      </p>

      <button
        class="outline-button full-width"
        :disabled="confirming"
        @click="resetScanner"
      >
        Scan another code
      </button>
    </div>

    <div v-if="success" class="scanner-card success-card">
      <div class="success-icon">✓</div>

      <h2>Pickup confirmed!</h2>

      <p class="subtitle">
        The reservation has been successfully marked as picked up.
      </p>

      <div class="success-status">PICKED UP</div>

      <button
        class="primary-button full-width"
        @click="resetScanner"
      >
        Scan another code
      </button>
    </div>
  </section>

  <ErrorModal
    :message="errorMessage"
    @close="errorMessage = ''"
  />
</template>

<style scoped>
.page-header {
  background: #005c5d;
  color: white;
  padding: 60px 24px;
  text-align: center;
}

.eyebrow {
  color: #c9e8dc;
  font-size: 12px;
  letter-spacing: 2px;
  font-weight: 700;
}

.page-header h1 {
  font-size: clamp(36px, 5vw, 58px);
  font-weight: 900;
  margin: 18px 0;
}

.page-header p {
  color: #e2efeb;
  font-size: 17px;
}

.scanner-section {
  max-width: 600px;
  margin: 0 auto;
  padding: 40px 24px 80px;
}

.scanner-card {
  background: white;
  border: 1px solid #e4e9e5;
  border-radius: 20px;
  padding: 32px;
  box-shadow: 0 4px 16px #00000008;
}

.scanner-icon,
.success-icon {
  width: 76px;
  height: 76px;
  display: grid;
  place-items: center;
  background: #e2f1eb;
  color: #005c5d;
  border-radius: 50%;
  font-size: 40px;
  margin: 0 auto 20px;
}

h2 {
  color: #005c5d;
  text-align: center;
  margin: 12px 0;
}

.subtitle {
  color: #718078;
  text-align: center;
  line-height: 1.6;
  font-size: 14px;
  margin-bottom: 24px;
}

.primary-button,
.outline-button {
  padding: 14px 24px;
  border-radius: 30px;
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
}

.primary-button {
  background: #005c5d;
  color: white;
  border: none;
}

.primary-button:hover {
  background: #004748;
}

.outline-button {
  background: white;
  color: #005c5d;
  border: 1px solid #005c5d;
  margin-top: 12px;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.full-width {
  width: 100%;
}

.camera-wrapper {
  border-radius: 15px;
  overflow: hidden;
  margin-bottom: 20px;
}

.camera-error,
.warning {
  background: #fff1d6;
  color: #946200;
  padding: 14px;
  border-radius: 12px;
  font-size: 14px;
  margin: 15px 0;
}

.upload-section {
  background: #f0f7f3;
  padding: 18px;
  border-radius: 12px;
  margin-top: 20px;
}

.upload-label {
  display: grid;
  gap: 12px;
  color: #005c5d;
  font-size: 14px;
  font-weight: 600;
}

.upload-label input {
  max-width: 100%;
}

.separator {
  display: flex;
  align-items: center;
  gap: 15px;
  margin: 25px 0;
  color: #718078;
  font-size: 12px;
}

.separator::before,
.separator::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e4e9e5;
}

form label {
  display: block;
  color: #005c5d;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

form input {
  box-sizing: border-box;
  width: 100%;
  border: 1px solid #d5e0dc;
  border-radius: 10px;
  padding: 14px;
  font-size: 14px;
}

form input:focus {
  outline: 2px solid #005c5d;
}

.dark {
  color: #005c5d;
  display: block;
  text-align: center;
}

.reservation-details {
  background: #f0f7f3;
  border-radius: 12px;
  padding: 20px;
  margin: 24px 0;
}

.reservation-details p {
  display: grid;
  gap: 6px;
  margin-bottom: 15px;
  color: #52665e;
  font-size: 14px;
  overflow-wrap: anywhere;
}

.status {
  color: #005c5d;
  font-weight: 700;
}

.success-card {
  text-align: center;
}

.success-status {
  background: #e2f1eb;
  color: #005c5d;
  font-weight: 700;
  padding: 15px;
  border-radius: 12px;
  margin-bottom: 24px;
}

@media (max-width: 600px) {
  .scanner-card {
    padding: 22px;
  }
}
</style>
