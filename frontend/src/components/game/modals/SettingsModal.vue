<script setup lang="ts">
import {useI18n} from "vue-i18n";

const {t} = useI18n();

const emit = defineEmits(['continue-game', 'leave-game'])

</script>

<template>
  <div class="settings-menu-backdrop" @click="emit('continue-game')">
    <div class="settings-menu" @click.stop>
      <h2>{{ t('modal.game.settings.title') }}</h2>
      <button @click="emit('continue-game')">{{ t('modal.game.settings.continue') }}</button>
      <button class="leave" @click="emit('leave-game')">{{ t('modal.game.settings.leave') }}</button>
    </div>
  </div>
</template>

<style scoped>
.settings-menu-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.settings-menu {
  background: rgba(15, 23, 42, 0.95);
  padding: 2rem 3rem;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  align-items: center;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.5);

  h2 {
    margin-bottom: 0.5rem;
  }

  button {
    min-width: 160px;
    padding: 0.5rem 1.5rem;
    margin-top: 0.25rem;
    border-radius: 999px;
    border: none;
    cursor: pointer;
    font-weight: 600;
    background-color: #1e6f93;
    color: white;
    transition: background 0.2s, transform 0.1s;
  }

  button.leave {
    background-color: #b91c1c;
  }

  button:hover {
    background-color: #2980b9;
    transform: translateY(-1px);
  }

  button.leave:hover {
    background-color: #dc2626;
  }

  button:active {
    transform: translateY(0);
  }
}
</style>