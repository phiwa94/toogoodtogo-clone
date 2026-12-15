
<script setup>
import { ref, computed, onMounted } from 'vue'
import OfferCard from '../components/OfferCard.vue'
import { getOffers, getStores } from '../services/api'
import ErrorModal from '../components/ErrorModal.vue'

const offers = ref([])
const stores = ref([])
const loading = ref(true)
const errorMessage = ref('')

const searchQuery = ref('')
const selectedCategory = ref('All offers')

const categories = [
  'All offers',
  'Bakery',
  'Restaurants',
  'Groceries',
]

async function loadOffers() {
  loading.value = true

  try {
    const [offerData, storeData] = await Promise.all([
      getOffers(),
      getStores(),
    ])

    offers.value = offerData
    stores.value = storeData
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    loading.value = false
  }
}

onMounted(loadOffers)

function getStore(storeId) {
  return stores.value.find(
    (store) => store.id === storeId
  ) || {
    name: 'Unknown store',
    city: '',
    street: '',
    postalCode: '',
    description: '',
  }
}

function getPresentation(offer) {
  const store = getStore(offer.storeId)

  const text = [
    offer.title,
    offer.description,
    store.name,
    store.description,
  ].join(' ').toLowerCase()

  if (/bakery|bread|pastr|croissant/.test(text)) {
    return {
      category: 'Bakery',
      image: '/bakery.jpg',
    }
  }

  if (/grocer|market|fruit|vegetable/.test(text)) {
    return {
      category: 'Groceries',
      image: '/groceries.jpg',
    }
  }

  if (/restaurant|meal|kitchen|dish/.test(text)) {
    return {
      category: 'Restaurants',
      image: '/restaurant.jpg',
    }
  }

  return {
    category: 'Other',
    image: '/hero-food.jpg',
  }
}

const filteredOffers = computed(() => {
  const query = searchQuery.value.toLowerCase().trim()

  return offers.value.filter((offer) => {
    const store = getStore(offer.storeId)
    const presentation = getPresentation(offer)

    const matchesSearch = [
      offer.title,
      offer.description,
      store.name,
      store.city,
      store.street,
    ].some((value) =>
      String(value ?? '').toLowerCase().includes(query)
    )

    const matchesCategory =
      selectedCategory.value === 'All offers' ||
      presentation.category === selectedCategory.value

    return matchesSearch && matchesCategory
  })
})
</script>

<template>
  <section class="offers-header">
    <span class="eyebrow">
      GOOD FOOD SHOULD NEVER GO TO WASTE
    </span>

    <h1>Discover food near you.</h1>

    <p>
      Save delicious food from your favourite local stores.
    </p>
  </section>

  <section class="offers-section">
    <div class="search-wrapper">
      <span>⌕</span>

      <input
        v-model="searchQuery"
        type="search"
        placeholder="Search for food, stores or locations..."
        aria-label="Search offers"
      />
    </div>

    <div class="categories">
      <button
        v-for="category in categories"
        :key="category"
        :class="{
          active: selectedCategory === category,
        }"
        :aria-pressed="selectedCategory === category"
        @click="selectedCategory = category"
      >
        {{ category }}
      </button>
    </div>

    <div class="results-header">
      <h2>Available Surprise Bags</h2>

      <span v-if="!loading">
        {{ filteredOffers.length }} offers found
      </span>
    </div>

    <div v-if="loading" class="empty-state">
      <h2>Loading offers...</h2>
      <p>Finding delicious food near you.</p>
    </div>

    <div
      v-else-if="filteredOffers.length > 0"
      class="offers-grid"
    >
      <OfferCard
        v-for="offer in filteredOffers"
        :key="offer.id"
        :offer="offer"
        :store="getStore(offer.storeId)"
        :presentation="getPresentation(offer)"
        @reserved="loadOffers"
      />
    </div>

    <div v-else class="empty-state">
      <h2>No offers found</h2>

      <p>
        Try another search or select a different category.
      </p>

      <button
        @click="
          searchQuery = '';
          selectedCategory = 'All offers'
        "
      >
        Show all offers
      </button>
    </div>
  </section>

  <ErrorModal
    :message="errorMessage"
    @close="errorMessage = ''"
  />
</template>

<style scoped>
.offers-header {
  background: #005c5d;
  color: white;
  padding: 60px 24px 80px;
  text-align: center;
}

.eyebrow {
  color: #c9e8dc;
  font-size: 12px;
  letter-spacing: 2px;
  font-weight: 700;
}

.offers-header h1 {
  font-size: clamp(36px, 5vw, 64px);
  line-height: 1.1;
  font-weight: 900;
  margin: 18px 0;
}

.offers-header p {
  color: #e2efeb;
  font-size: 17px;
}

.offers-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 32px 80px;
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: 15px;
  background: white;
  border: 1px solid #e4e9e5;
  border-radius: 50px;
  padding: 16px 24px;
  max-width: 700px;
  margin: -30px auto 32px;
  position: relative;
  box-shadow: 0 5px 20px #00000010;
}

.search-wrapper span {
  color: #005c5d;
  font-size: 28px;
}

.search-wrapper input {
  border: none;
  outline: none;
  background: transparent;
  width: 100%;
  font-size: 15px;
  color: #20332c;
}

.search-wrapper:focus-within {
  outline: 2px solid #005c5d;
}

.categories {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 48px;
}

.categories button {
  background: white;
  border: 1px solid #d5e0dc;
  color: #005c5d;
  padding: 12px 24px;
  border-radius: 30px;
  font-weight: 600;
}

.categories button:hover {
  background: #dceee7;
}

.categories button.active {
  background: #005c5d;
  color: white;
  border-color: #005c5d;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.results-header h2 {
  color: #005c5d;
  font-size: 26px;
}

.results-header span {
  color: #718078;
  font-size: 14px;
}

.offers-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.empty-state {
  text-align: center;
  padding: 70px 20px;
}

.empty-state h2 {
  color: #005c5d;
  margin-bottom: 12px;
}

.empty-state p {
  color: #718078;
}

.empty-state button {
  background: #005c5d;
  color: white;
  border: none;
  border-radius: 30px;
  padding: 14px 24px;
  margin-top: 24px;
}

@media (max-width: 1000px) {
  .offers-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 650px) {
  .offers-grid {
    grid-template-columns: 1fr;
  }

  .offers-section {
    padding: 0 20px 50px;
  }

  .results-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
