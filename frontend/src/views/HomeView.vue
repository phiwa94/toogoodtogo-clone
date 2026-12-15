
<template>
  <section class="hero">
    <div class="hero-content">
      <span class="eyebrow">GOOD FOR YOU. GOOD FOR THE PLANET.</span>

      <h1>Save food.<br />Save money.<br />Make a difference.</h1>

      <p>
        Discover delicious surplus food from local bakeries,
        restaurants and supermarkets at a fraction of the price.
      </p>

      <RouterLink to="/offers" class="hero-button">
        Find food near you →
      </RouterLink>
    </div>

    <div class="hero-image">
      <img src="/hero-food.jpg" alt="Fresh food and bakery products" />
    </div>
  </section>

  <section class="how-it-works">
    <span class="section-label">SMALL ACTIONS. BIG IMPACT.</span>
    <h2>How does it work?</h2>

    <div class="steps">
      <article class="step">
        <span class="step-number">01</span>
        <h3>Discover</h3>
        <p>Explore available Surprise Bags from local stores.</p>
      </article>

      <article class="step">
        <span class="step-number">02</span>
        <h3>Reserve</h3>
        <p>Choose your favourite offer and reserve your bag.</p>
      </article>

      <article class="step">
        <span class="step-number">03</span>
        <h3>Collect</h3>
        <p>Pick up your food and help reduce food waste.</p>
      </article>
    </div>
  </section>
</template>

<style scoped>
.hero {
  background: #005c5d;
  color: white;
  min-height: 580px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  align-items: center;
  gap: 60px;
  padding: 70px 8%;
}

.eyebrow {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  color: #c9e8dc;
}

.hero h1 {
  font-size: clamp(42px, 5vw, 78px);
  font-weight: 900;
  line-height: 1.05;
  letter-spacing: -2px;
  margin: 24px 0;
}

.hero p {
  max-width: 480px;
  font-size: 18px;
  line-height: 1.7;
  color: #e2efeb;
}

.hero-button {
  display: inline-block;
  background: white;
  color: #005c5d;
  padding: 17px 30px;
  border-radius: 50px;
  font-weight: 700;
  margin-top: 32px;
  transition: background 0.2s;
}

.hero-button:hover {
  background: #c9e8dc;
}

.hero-image img {
  width: 100%;
  height: 460px;
  object-fit: cover;
  border-radius: 24px;
}

.how-it-works {
  padding: 80px 8%;
  text-align: center;
  background: #faf9f5;
}

.section-label {
  color: #005c5d;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
}

.how-it-works h2 {
  font-size: 42px;
  color: #005c5d;
  margin: 16px 0 40px;
}

.steps {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.step {
  background: white;
  padding: 40px 24px;
  border-radius: 20px;
  border: 1px solid #e4e9e5;
}

.step-number {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 58px;
  height: 58px;
  background: #dceee7;
  color: #005c5d;
  border-radius: 50%;
  font-size: 22px;
  font-weight: 800;
}

.step h3 {
  color: #005c5d;
  font-size: 24px;
  margin: 20px 0 12px;
}

.step p {
  color: #52665e;
  line-height: 1.6;
}

@media (max-width: 800px) {
  .hero {
    grid-template-columns: 1fr;
    padding: 50px 24px;
    gap: 32px;
  }

  .hero-image img {
    height: 300px;
  }

  .steps {
    grid-template-columns: 1fr;
  }
}
</style>
