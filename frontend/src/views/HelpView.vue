
<script setup>
import { ref } from 'vue'

const activeQuestion = ref(null)

const questions = [
  {
    question: 'How does Too Good To Go work?',
    answer: 'Browse available food offers, choose a Surprise Bag and collect it during the specified pickup time.',
  },
  {
    question: 'What is a Surprise Bag?',
    answer: 'A Surprise Bag contains surplus food from a participating store. Its contents depend on what is available that day.',
  },
  {
    question: 'How do I find food near me?',
    answer: 'Visit the Food nearby page to browse available offers and participating stores.',
  },
  {
    question: 'Do I need an account?',
    answer: 'You can browse offers without an account. An account is required for reservations.',
  },
  {
    question: 'How do I create an account?',
    answer: 'Click Sign up in the navigation bar and complete the registration form.',
  },
  {
    question: 'When can I collect my food?',
    answer: 'Each offer includes a pickup time. Make sure to arrive within the specified time window.',
  },
  {
    question: 'Can I choose what is inside my Surprise Bag?',
    answer: 'The contents depend on the surplus food available. Contact the store if you have questions about ingredients or allergens.',
  },
  {
    question: 'Why is an offer no longer available?',
    answer: 'Offers have limited availability and may become unavailable when all portions have been reserved.',
  },
]

function toggleQuestion(index) {
  activeQuestion.value =
    activeQuestion.value === index ? null : index
}
</script>

<template>
  <main class="help-page">
    <section class="help-hero">
      <span class="eyebrow">WE ARE HERE FOR YOU</span>

      <h1>How can we help?</h1>

      <p>
        Everything you need to know about saving food
        and using our platform.
      </p>
    </section>

    <section class="faq-section">
      <span class="section-label">HELP CENTER</span>

      <h2>Frequently asked questions</h2>

      <p class="subtitle">
        Find answers to the most common questions.
      </p>

      <div class="faq-list">
        <div
          v-for="(item, index) in questions"
          :key="index"
          class="faq-item"
          :class="{ active: activeQuestion === index }"
        >
          <button
            class="faq-question"
            type="button"
            :aria-expanded="activeQuestion === index"
            :aria-controls="`faq-answer-${index}`"
            @click="toggleQuestion(index)"
          >
            <span>{{ item.question }}</span>

            <span class="faq-icon" aria-hidden="true">
              {{ activeQuestion === index ? '−' : '+' }}
            </span>
          </button>

          <div
            v-show="activeQuestion === index"
            :id="`faq-answer-${index}`"
            class="faq-answer"
          >
            {{ item.answer }}
          </div>
        </div>
      </div>

      <div class="bottom-section">
        <h2>Ready to make a difference?</h2>

        <p>
          Discover delicious food and help reduce food waste.
        </p>

        <RouterLink to="/offers" class="browse-button">
          Explore food nearby
        </RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.help-page {
  background: #faf9f5;
  min-height: 100vh;
}

.help-hero {
  background: #005c5d;
  color: white;
  text-align: center;
  padding: 85px 24px 95px;
}

.eyebrow {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 3px;
}

.help-hero h1 {
  font-size: clamp(40px, 6vw, 68px);
  font-weight: 900;
  margin: 20px 0;
  line-height: 1.1;
}

.help-hero p {
  font-size: 18px;
  line-height: 1.6;
  max-width: 550px;
  margin: auto;
  opacity: 0.9;
}

.faq-section {
  max-width: 900px;
  margin: auto;
  padding: 65px 24px;
}

.section-label {
  display: block;
  text-align: center;
  color: #005c5d;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
}

.faq-section h2 {
  text-align: center;
  color: #005c5d;
  font-size: clamp(28px, 4vw, 38px);
  margin: 15px 0;
}

.subtitle {
  text-align: center;
  color: #718078;
  margin-bottom: 40px;
}

.faq-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.faq-item {
  background: white;
  border: 1px solid #dce5df;
  border-radius: 14px;
  overflow: hidden;
  transition: border-color 0.2s;
}

.faq-item.active {
  border-color: #005c5d;
}

.faq-question {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  padding: 23px;
  border: none;
  background: transparent;
  text-align: left;
  color: #005c5d;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
}

.faq-question:hover {
  background: #f0f7f3;
}

.faq-icon {
  font-size: 25px;
  font-weight: 500;
}

.faq-answer {
  padding: 0 23px 24px;
  color: #555;
  font-size: 15px;
  line-height: 1.8;
}

.bottom-section {
  text-align: center;
  margin-top: 60px;
  padding: 40px 20px;
  background: #e5f1eb;
  border-radius: 20px;
}

.bottom-section h2 {
  font-size: 28px;
}

.bottom-section p {
  color: #52665c;
  margin: 15px 0 25px;
}

.browse-button {
  display: inline-block;
  background: #005c5d;
  color: white;
  padding: 15px 28px;
  border-radius: 40px;
  font-weight: 700;
  text-decoration: none;
}

.browse-button:hover {
  background: #004748;
}

@media (max-width: 600px) {
  .help-hero {
    padding: 60px 20px;
  }

  .faq-section {
    padding: 40px 16px;
  }

  .faq-question {
    padding: 18px;
    font-size: 15px;
  }
}
</style>
