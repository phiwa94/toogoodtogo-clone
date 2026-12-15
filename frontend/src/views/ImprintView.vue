
<template>
  <main class="imprint-page">
    <section class="imprint-hero">
      <span>LEGAL INFORMATION</span>
      <h1>Imprint</h1>
      <p>Information about our platform and academic project.</p>
    </section>

    <section class="imprint-content">
      <div class="info-card">
        <h2>Project information</h2>
        <p><strong>Project:</strong> Too Good To Go Clone</p>
        <p><strong>Institution:</strong> FH Technikum Wien</p>
        <p><strong>Course:</strong> Frontend Web Engineering</p>
        <p><strong>Academic year:</strong> 2026/2027</p>
      </div>

      <div class="info-card">
        <h2>About this website</h2>
        <p>
          This website was developed as part of an academic
          semester project at FH Technikum Wien.
          Its purpose is to demonstrate a web application
          that helps reduce food waste.
        </p>
      </div>

      <div class="info-card">
        <h2>Disclaimer</h2>
        <p>
          This platform is an educational prototype and is
          not affiliated with the official Too Good To Go
          company. It is not intended for commercial use.
        </p>
      </div>

      <div class="info-card">
        <h2>Copyright</h2>
        <p>
          All third-party trademarks and brand names belong
          to their respective owners. This project is
          intended for educational purposes only.
        </p>
      </div>

      <div class="info-card">
        <h2>Contact</h2>
        <p>
          For questions about the application, please visit
          our Help page.
        </p>

        <RouterLink to="/help" class="help-button">
          Visit Help Center
        </RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.imprint-page {
  background: #faf9f5;
  min-height: 100vh;
}

.imprint-hero {
  background: #005c5d;
  color: white;
  text-align: center;
  padding: 80px 24px;
}

.imprint-hero span {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 3px;
}

.imprint-hero h1 {
  font-size: clamp(40px, 6vw, 68px);
  font-weight: 900;
  margin: 20px 0;
}

.imprint-hero p {
  font-size: 18px;
  opacity: 0.9;
}

.imprint-content {
  max-width: 900px;
  margin: auto;
  padding: 55px 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  background: white;
  border: 1px solid #dce5df;
  border-radius: 16px;
  padding: 30px;
}

.info-card h2 {
  color: #005c5d;
  font-size: 24px;
  margin-bottom: 18px;
}

.info-card p {
  color: #555;
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 8px;
}

.help-button {
  display: inline-block;
  background: #005c5d;
  color: white;
  padding: 13px 25px;
  border-radius: 40px;
  font-weight: 700;
  text-decoration: none;
  margin-top: 15px;
}

.help-button:hover {
  background: #004748;
}

@media (max-width: 600px) {
  .imprint-hero {
    padding: 55px 20px;
  }

  .imprint-content {
    padding: 30px 16px;
  }

  .info-card {
    padding: 22px;
  }
}
</style>
