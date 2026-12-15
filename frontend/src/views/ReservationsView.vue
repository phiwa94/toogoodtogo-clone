
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import QRCode from 'qrcode'
import { currentUser } from '@/services/auth'
import {
  getUserReservations,
  getOffers,
  getStores,
} from '@/services/api'
import ErrorModal from '@/components/ErrorModal.vue'

const router = useRouter()

const reservations = ref([])
const offers = ref([])
const stores = ref([])
const loading = ref(true)
const errorMessage = ref('')

const selectedReservation = ref(null)
const qrImage = ref('')
const showQR = ref(false)

async function loadReservations() {
  if (!currentUser.value) {
    router.replace('/login')
    return
  }

  loading.value = true

  try {
    const [reservationData, offerData, storeData] =
      await Promise.all([
        getUserReservations(currentUser.value.id),
        getOffers(),
        getStores(),
      ])

    reservations.value = reservationData.sort(
      (a, b) => new Date(b.createdAt) - new Date(a.createdAt)
    )

    offers.value = offerData
    stores.value = storeData
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    loading.value = false
  }
}

onMounted(loadReservations)

function getOffer(id) {
  return offers.value.find(offer => offer.id === id)
}

function getStore(reservation) {
  const offer = getOffer(reservation.offerId)

  return stores.value.find(
    store => store.id === offer?.storeId
  )
}

function getTitle(reservation) {
  return getOffer(reservation.offerId)?.title ||
    'Surprise Bag'
}

function formatDate(date) {
  if (!date) return 'Unavailable'

  return new Date(date).toLocaleString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatStatus(status) {
  const labels = {
    RESERVED: 'Reserved',
    PICKED_UP: 'Picked up',
    CANCELLED: 'Cancelled',
  }

  return labels[status] || status
}

async function openQR(reservation) {
  if (reservation.status !== 'RESERVED') return

  try {
    qrImage.value = await QRCode.toDataURL(
      reservation.id,
      {
        width: 280,
        margin: 3,
        errorCorrectionLevel: 'M',
      }
    )

    selectedReservation.value = reservation
    showQR.value = true
  } catch {
    errorMessage.value = 'Unable to generate QR code.'
  }
}

function closeQR() {
  showQR.value = false
  selectedReservation.value = null
  qrImage.value = ''
}
</script>

<template>
  <section class="page-header">
    <span class="eyebrow">SAVE FOOD. MAKE A DIFFERENCE.</span>
    <h1>My Reservations</h1>
    <p>Manage your Surprise Bags and pickup details.</p>
  </section>

  <section class="reservations-section">
    <div class="section-heading">
      <h2>Your Surprise Bags</h2>

      <button class="outline-button" @click="loadReservations">
        Refresh
      </button>
    </div>

    <div v-if="loading" class="empty-state">
      <h2>Loading reservations...</h2>
    </div>

    <div v-else-if="reservations.length === 0" class="empty-state">
      <h2>No reservations yet</h2>

      <p>Discover delicious food and reserve your first Surprise Bag.</p>

      <RouterLink to="/offers" class="primary-button">
        Discover food
      </RouterLink>
    </div>

    <div v-else class="reservations-list">
      <article
        v-for="reservation in reservations"
        :key="reservation.id"
        class="reservation-card"
      >
        <div class="card-heading">
          <div>
            <span class="store-name">
              {{ getStore(reservation)?.name || 'Store' }}
            </span>

            <h2>{{ getTitle(reservation) }}</h2>
          </div>

          <span
            class="status"
            :class="reservation.status.toLowerCase()"
          >
            {{ formatStatus(reservation.status) }}
          </span>
        </div>

        <div class="details">
          <p>
            <strong>Quantity:</strong>
            {{ reservation.quantity }} bag(s)
          </p>

          <p>
            <strong>Reserved on:</strong>
            {{ formatDate(reservation.createdAt) }}
          </p>

          <p>
            <strong>Pickup:</strong>
            {{ formatDate(getOffer(reservation.offerId)?.pickupStart) }}
          </p>

          <p v-if="getStore(reservation)">
            <strong>Location:</strong>
            {{ getStore(reservation).street }},
            {{ getStore(reservation).city }}
          </p>
        </div>

        <div class="card-footer">
          <span class="reservation-id">
            Reservation #{{ reservation.id.slice(0, 8) }}
          </span>

          <button
            v-if="reservation.status === 'RESERVED'"
            class="primary-button"
            @click="openQR(reservation)"
          >
            Show pickup QR code
          </button>

          <span
            v-else-if="reservation.status === 'PICKED_UP'"
            class="completed"
          >
            ✓ Successfully collected
          </span>
        </div>
      </article>
    </div>
  </section>

  <Teleport to="body">
    <div
      v-if="showQR"
      class="modal-overlay"
      @click.self="closeQR"
    >
      <div
        class="qr-modal"
        role="dialog"
        aria-modal="true"
        aria-label="Pickup QR code"
      >
        <button
          class="close-button"
          aria-label="Close"
          @click="closeQR"
        >
          ×
        </button>

        <span class="eyebrow modal-eyebrow">
          READY FOR PICKUP
        </span>

        <h2>Your pickup QR code</h2>

        <p>{{ getTitle(selectedReservation) }}</p>

        <img
          :src="qrImage"
          class="qr-image"
          alt="Reservation pickup QR code"
        />

        <p>
          Show this QR code at the store to collect your
          Surprise Bag.
        </p>

        <div class="qr-reference">
          {{ selectedReservation.id }}
        </div>

        <button class="primary-button full-width" @click="closeQR">
          Done
        </button>
      </div>
    </div>
  </Teleport>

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

.reservations-section {
  max-width: 950px;
  margin: 0 auto;
  padding: 40px 24px 80px;
}

.section-heading,
.card-heading,
.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.section-heading {
  margin-bottom: 24px;
}

h2 {
  color: #005c5d;
}

.reservations-list {
  display: grid;
  gap: 20px;
}

.reservation-card {
  background: white;
  border: 1px solid #e4e9e5;
  border-radius: 20px;
  padding: 28px;
  box-shadow: 0 4px 16px #00000008;
}

.store-name {
  font-size: 13px;
  color: #718078;
  font-weight: 600;
}

.card-heading h2 {
  margin-top: 6px;
  font-size: 23px;
}

.status {
  padding: 8px 15px;
  border-radius: 30px;
  font-size: 13px;
  font-weight: 700;
}

.reserved {
  background: #fff1d6;
  color: #946200;
}

.picked_up {
  background: #e2f1eb;
  color: #005c5d;
}

.cancelled {
  background: #f9e3e3;
  color: #a63b3b;
}

.details {
  background: #f0f7f3;
  border-radius: 12px;
  padding: 18px;
  margin: 22px 0;
  display: grid;
  gap: 10px;
  color: #52665e;
  font-size: 14px;
}

.reservation-id {
  color: #718078;
  font-size: 13px;
}

.primary-button,
.outline-button {
  display: inline-block;
  padding: 13px 24px;
  border-radius: 30px;
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  text-decoration: none;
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
}

.completed {
  color: #005c5d;
  font-weight: 600;
  font-size: 14px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-state p {
  color: #718078;
  margin: 16px 0 24px;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: #00000088;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  z-index: 1000;
}

.qr-modal {
  position: relative;
  box-sizing: border-box;
  background: white;
  width: 100%;
  max-width: 440px;
  max-height: 90vh;
  overflow-y: auto;
  padding: 32px;
  border-radius: 20px;
  text-align: center;
}

.modal-eyebrow {
  color: #005c5d;
}

.qr-modal h2 {
  margin: 15px 0;
}

.qr-modal p {
  color: #52665e;
  line-height: 1.6;
  font-size: 14px;
}

.qr-image {
  display: block;
  width: 100%;
  max-width: 280px;
  margin: 15px auto;
}

.qr-reference {
  background: #f0f7f3;
  padding: 12px;
  border-radius: 10px;
  color: #52665e;
  font-size: 11px;
  overflow-wrap: anywhere;
  margin: 20px 0;
}

.close-button {
  position: absolute;
  top: 10px;
  right: 15px;
  background: none;
  border: none;
  font-size: 28px;
  color: #777;
  cursor: pointer;
}

.full-width {
  width: 100%;
}

@media (max-width: 600px) {
  .reservation-card {
    padding: 20px;
  }

  .card-footer .primary-button {
    width: 100%;
  }
}
</style>
