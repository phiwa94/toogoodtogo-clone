
<script setup>
defineProps({
  message: {
    type: String,
    default: '',
  },
})

defineEmits(['close'])
</script>

<template>
  <Teleport to="body">
    <div
      v-if="message"
      class="modal-overlay"
      @click.self="$emit('close')"
      @keydown.esc="$emit('close')"
    >
      <div
        class="error-modal"
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="error-title"
        aria-describedby="error-message"
      >
        <button
          class="close-btn"
          aria-label="Close"
          @click="$emit('close')"
        >
          ×
        </button>

        <div class="error-icon">!</div>

        <h2 id="error-title">Something went wrong</h2>

        <p id="error-message">{{ message }}</p>

        <button
          class="confirm-btn"
          @click="$emit('close')"
        >
          OK
        </button>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.error-modal {
  position: relative;
  background: white;
  width: 100%;
  max-width: 420px;
  padding: 36px;
  border-radius: 20px;
  text-align: center;
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.2);
}

.close-btn {
  position: absolute;
  top: 12px;
  right: 16px;
  border: none;
  background: transparent;
  font-size: 28px;
  color: #777;
  cursor: pointer;
}

.error-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #fce8e8;
  color: #c0392b;
  font-size: 36px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.error-modal h2 {
  color: #005c5d;
  font-size: 24px;
  margin-bottom: 12px;
}

.error-modal p {
  color: #555;
  font-size: 15px;
  line-height: 1.6;
  margin-bottom: 24px;
  overflow-wrap: anywhere;
}

.confirm-btn {
  background: #005c5d;
  color: white;
  border: none;
  border-radius: 40px;
  padding: 12px 40px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
}

.confirm-btn:hover {
  background: #004748;
}
</style>
