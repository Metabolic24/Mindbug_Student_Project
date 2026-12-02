<script setup lang="ts">
import Card from "@/components/game/cards/Card.vue";

// Declare the interface for the data given by the parent component
interface Props {
  cards: CardInterface[]
  visibility: 'self' | 'ally' | 'enemy'
  selectedCard?: CardInterface
}
defineProps<Props>()

// Declare events emitted by this component
const emit = defineEmits(['card-selected', 'card-preview'])

</script>

<template>
  <div class="hand" :class="{ 'hand--top': visibility === 'enemy', 'hand--bottom': visibility !== 'enemy' }">
    <card
      v-for="card in cards"
      :key="card.uuid"
      :card="card"
      :context="visibility === 'enemy' ? 'opponent-hand' : 'player-hand'"
      :visibility="visibility"
      :selected="card.uuid === selectedCard?.uuid"
      :clickable="visibility === 'self'"
      @click="emit('card-selected', card)"
      @preview="emit('card-preview', card)"
    />
  </div>
</template>

<style scoped>
.hand {
  position: relative;
  width: max-content;
  max-width: 100%;
  margin: 0 auto;

  display: flex;
  justify-content: center;
  gap: 5px;
  pointer-events: none;
}

.hand > * {
  pointer-events: auto;
}

.hand--top {
  transform: translateY(-30px);
}

.hand--bottom {
  transform: translateY(25px);
}
</style>
