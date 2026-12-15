
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { isAuthenticated } from '@/services/auth'
import { createReservation } from '@/services/api'
import ErrorModal from './ErrorModal.vue'

const props = defineProps({
  offer: {
    type: Object,
    required: true,
  },
  store: {
    type: Object,
    required: true,
  },
  presentation: {
    type: Object,
    required: true,
  },
})

const emit = defineEmits(['reserved'])

const router = useRouter()
const showReservation = ref(false)
const showSuccess = ref(false)
const reserving = ref(false)
const quantity = ref(1)
const errorMessage = ref('')

function handleReserve() {
  if (props.offer.quantityAvailable <= 0) return

  if (!isAuthenticated.value) {
    router.push('/login')
    return
  }

  quantity.value = 1
  showReservation.value = true
}

function closeReservation() {
  if (!reserving.value) {
    showReservation.value = false
  }
}

async function confirmReservation() {
  if (reserving.value) return

  if (!isAuthenticated.value) {
    router.push('/login')
    return
  }

  if (
    !Number.isInteger(quantity.value) ||
    quantity.value < 1 ||
    quantity.value > props.offer.quantityAvailable
  ) {
    errorMessage.value = 'Please select a valid quantity.'
    return
  }

  reserving.value = true

  try {
    await createReservation(
      props.offer.id,
      quantity.value
    )

    showReservation.value = false
    showSuccess.value = true
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    reserving.value = false
  }
}

function finishReservation() {
  showSuccess.value = false
  emit('reserved')
}

function openReservations() {
  showSuccess.value = false
  emit('reserved')
  router.push('/reservations')
}

function formatTime(date) {
  return new Date(date).toLocaleTimeString('en-GB', {
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatDate(date) {
  return new Date(date).toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short',
  })
}

function formatPrice(price) {
  return Number(price).toFixed(2)
}
</script>

<template>
  <article class="offer-card">
    <div class="image-wrapper">
      <img
        :src="presentation.image"
        :alt="offer.title"
      />

      <span class="availability">
        {{ offer.quantityAvailable }} left
      </span>
    </div>

    <div class="card-content">
      <span class="store-name">{{ store.name }}</span>

      <h2>{{ offer.title }}</h2>

      <p class="description">
        {{ offer.description }}
      </p>

      <div class="details">
        <p>📍 {{ store.street }}, {{ store.city }}</p>

        <p>
          🕒 {{ formatDate(offer.pickupStart) }},
          {{ formatTime(offer.pickupStart) }}
          – {{ formatTime(offer.pickupEnd) }}
        </p>
      </div>

      <div class="price-row">
        <span class="original-price">
          €{{ formatPrice(offer.originalValue) }}
        </span>

        <span class="current-price">
          €{{ formatPrice(offer.price) }}
        </span>
      </div>

      <button
        type="button"
        class="reserve-button"
        :disabled="offer.quantityAvailable <= 0"
        @click="handleReserve"
      >
        {{ offer.quantityAvailable > 0
          ? 'Reserve bag'
          : 'Sold out' }}
      </button>
    </div>

    <Teleport to="body">
      <div
        v-if="showReservation"
        class="reservation-overlay"
        @click.self="closeReservation"
      >
        <div
          class="reservation-modal"
          role="dialog"
          aria-modal="true"
          aria-label="Reservation details"
        >
          <button
            class="close-button"
            aria-label="Close"
            :disabled="reserving"
            @click="closeReservation"
          >
            ×
          </button>

          <span class="modal-label">SAVE GOOD FOOD</span>

          <h2>Reservation details</h2>

          <img
            class="modal-image"
            :src="presentation.image"
            :alt="offer.title"
          />

          <h3>{{ offer.title }}</h3>

          <p>{{ store.name }}</p>

          <div class="reservation-details">
            <p>
              <strong>Location:</strong>
              {{ store.street }}, {{ store.city }}
            </p>

            <p>
              <strong>Pickup:</strong>
              {{ formatDate(offer.pickupStart) }},
              {{ formatTime(offer.pickupStart) }}
              – {{ formatTime(offer.pickupEnd) }}
            </p>

            <div class="quantity-row">
              <strong>Quantity:</strong>

              <div class="quantity-control">
                <button
                  :disabled="quantity <= 1 || reserving"
                  @click="quantity--"
                >
                  −
                </button>

                <span>{{ quantity }}</span>

                <button
                  :disabled="
                    quantity >= offer.quantityAvailable ||
                    reserving
                  "
                  @click="quantity++"
                >
                  +
                </button>
              </div>
            </div>

            <p class="total">
              <strong>Total:</strong>
              €{{ formatPrice(offer.price * quantity) }}
            </p>
          </div>

          <button
            class="reserve-button"
            :disabled="reserving"
            @click="confirmReservation"
          >
            {{ reserving
              ? 'Reserving...'
              : 'Confirm reservation' }}
          </button>

          <button
            class="secondary-button"
            :disabled="reserving"
            @click="closeReservation"
          >
            Cancel
          </button>
        </div>
      </div>

      <div
        v-if="showSuccess"
        class="reservation-overlay"
      >
        <div
          class="reservation-modal success-modal"
          role="dialog"
          aria-modal="true"
          aria-label="Reservation confirmed"
        >
          <div class="success-icon">✓</div>

          <h2>Reservation confirmed!</h2>

          <p>
            Your Surprise Bag has been reserved.
            You can find your pickup details in
            My Reservations.
          </p>

          <button
            class="reserve-button"
            @click="openReservations"
          >
            My Reservations
          </button>

          <button
            class="secondary-button"
            @click="finishReservation"
          >
            Continue browsing
          </button>
        </div>
      </div>
    </Teleport>

    <ErrorModal
      :message="errorMessage"
      @close="errorMessage = ''"
    />
  </article>
</template>

<style scoped>
.offer-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  border: 1px solid #e4e9e5;
  box-shadow: 0 4px 16px #00000008;
  transition: transform 0.2s, box-shadow 0.2s;
  display: flex;
  flex-direction: column;
}

.offer-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 24px #00000012;
}

.image-wrapper {
  position: relative;
}

.image-wrapper img {
  width: 100%;
  height: 220px;
  object-fit: cover;
  display: block;
}

.availability {
  position: absolute;
  top: 14px;
  right: 14px;
  background: white;
  color: #005c5d;
  padding: 8px 14px;
  border-radius: 30px;
  font-size: 13px;
  font-weight: 700;
}

.card-content {
  padding: 24px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.store-name {
  font-size: 13px;
  color: #718078;
  font-weight: 600;
}

h2 {
  font-size: 23px;
  color: #005c5d;
  margin: 8px 0 12px;
}

.description {
  color: #52665e;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 20px;
}

.details {
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 13px;
  color: #52665e;
  margin-top: auto;
}

.price-row {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  margin: 22px 0;
  padding-top: 18px;
  border-top: 1px solid #e4e9e5;
}

.original-price {
  color: #87918c;
  text-decoration: line-through;
  font-size: 15px;
}

.current-price {
  color: #005c5d;
  font-size: 28px;
  font-weight: 800;
}

.reserve-button {
  display: block;
  width: 100%;
  background: #005c5d;
  color: white;
  padding: 14px;
  border-radius: 30px;
  text-align: center;
  font-weight: 700;
  border: none;
  cursor: pointer;
  font-size: 15px;
}

.reserve-button:hover {
  background: #004748;
}

.reserve-button:disabled {
  background: #b7c5c0;
  cursor: not-allowed;
}

.reservation-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  z-index: 1000;
}

.reservation-modal {
  position: relative;
  box-sizing: border-box;
  width: 100%;
  max-width: 460px;
  max-height: 85vh;
  overflow-y: auto;
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 15px 50px #00000030;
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

.modal-label {
  color: #005c5d;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
}

.modal-image {
  width: 100%;
  height: 170px;
  object-fit: cover;
  border-radius: 12px;
  margin: 12px 0;
}

.reservation-modal h3 {
  color: #005c5d;
  margin-bottom: 8px;
}

.reservation-modal p {
  color: #52665e;
  font-size: 14px;
  line-height: 1.6;
}

.reservation-details {
  background: #f0f7f3;
  border-radius: 12px;
  padding: 16px;
  margin: 20px 0;
}

.reservation-details p {
  margin-bottom: 8px;
}

.quantity-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #005c5d;
  margin: 15px 0;
  font-size: 14px;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 16px;
}

.quantity-control button {
  width: 32px;
  height: 32px;
  border: 1px solid #005c5d;
  background: white;
  color: #005c5d;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
}

.quantity-control button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.total {
  border-top: 1px solid #d5e0dc;
  padding-top: 12px;
  font-weight: 700;
}

.secondary-button {
  display: block;
  width: 100%;
  padding: 12px;
  margin-top: 10px;
  border: none;
  background: transparent;
  color: #005c5d;
  font-weight: 600;
  cursor: pointer;
}

.success-modal {
  text-align: center;
}

.success-icon {
  width: 70px;
  height: 70px;
  display: grid;
  place-items: center;
  margin: 0 auto 20px;
  border-radius: 50%;
  background: #e2f1eb;
  color: #005c5d;
  font-size: 36px;
}

.success-modal p {
  margin-bottom: 24px;
}
</style>
