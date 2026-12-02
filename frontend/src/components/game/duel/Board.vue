<script setup lang="ts">
import Card from "@/components/game/cards/Card.vue";
import DiscardPile from "@/components/game/discard/DiscardPile.vue";
import {ref, Ref} from "vue";
import DiscardModal from "@/components/game/discard/DiscardModal.vue";
import BoardButtons from "@/components/game/duel/BoardButtons.vue";
import BoardMiddleArea from "@/components/game/duel/BoardMiddleArea.vue";

// Declare the interface for the data given by the parent component
interface Props {
  gameState: GameStateInterface

  selectedCard?: SelectedCardInterface
  pickedCard?: CardInterface
  attackingCard?: CardInterface
}

const props = defineProps<Props>()

// Declare events emitted by this component
const emit = defineEmits(['button-clicked', 'card-selected', 'card-preview'])

function onCardSelected(card: CardInterface): void {
  const isCurrentPlayerTurn = props.gameState?.currentPlayerID === props.gameState?.player.uuid

  if ((isCurrentPlayerTurn && !props.attackingCard && card.ableToAttack) || // Attack case
      (!isCurrentPlayerTurn && props.attackingCard && card.ableToBlock && // Block case
          (props.attackingCard.keywords?.includes("SNEAKY") && card.keywords?.includes("SNEAKY") ||
              !props.attackingCard.keywords?.includes("SNEAKY")))) {
    emit('card-selected', card)
  }
}

function onOpponentCardSelected(card: CardInterface): void {
  if (props.gameState?.currentPlayerID === props.gameState?.player.uuid && props.gameState?.choice?.type === "HUNTER") { // Hunter case
    emit('card-selected', card)
  }
}

function onCardPreview(card: CardInterface): void {
  emit('card-preview', card)
}

const discardModalData: Ref<DiscardModalDataInterface | undefined> = ref(undefined);
const isDiscardModalVisible: Ref<boolean> = ref(false);

function displayDiscardModal(cards: CardInterface[], self: boolean, playerName: string) {
  discardModalData.value = {
    cards,
    self,
    playerName,
  };
  isDiscardModalVisible.value = true;
}

// Triggered when the player wants to close the modal
function closeModal() {
  isDiscardModalVisible.value = false;
}
</script>

<template>
  <div class="row board">
    <div class="col-2 discards">
      <discard-pile position="bottom" :cards="gameState.opponents[0].discard"
                    @clicked="displayDiscardModal(gameState.opponents[0].discard, false ,gameState.opponents[0].name)"/>
      <discard-pile :cards="gameState.player.discard" position="top"
                    @clicked="displayDiscardModal(gameState.player.discard, true ,gameState.player.name)"/>
    </div>
    <div class="col-8">
      <div class="cards">
        <card
            v-for="card in gameState?.opponents[0].board"
            :key="card.uuid"
            :card="card"
            context="opponent-board"
            visibility="enemy"
            :selected="card.uuid === selectedCard?.uuid"
            :attacking="card.uuid === attackingCard?.uuid"
            :clickable="true"
            @click="onOpponentCardSelected"
            @preview="onCardPreview"
        />
      </div>
      <board-middle-area
          :game-state="gameState"
          :picked-card="pickedCard"
          :attacking-card="attackingCard"
          @card-preview="onCardPreview"
      />
      <div class="cards">
        <card
            v-for="card in gameState?.player.board"
            :key="card.uuid"
            :card="card"
            context="player-board"
            visibility="enemy"
            :selected="card.uuid === selectedCard?.uuid"
            :attacking="card.uuid === attackingCard?.uuid"
            :clickable="true"
            @click="onCardSelected"
            @preview="onCardPreview"
        />
      </div>
    </div>
    <div class="col-2">
      <board-buttons :game-state="gameState" :picked-card="pickedCard" :attacking-card="attackingCard"
                     :selected-card="selectedCard" @button-clicked="emit('button-clicked', $event)"/>
    </div>
  </div>
  <discard-modal
      v-if="isDiscardModalVisible"
      :data="discardModalData as DiscardModalDataInterface"
      @closeModal="closeModal()"
      @card-preview="emit('card-preview', $event)"
  />
</template>

<style scoped>
.board {
  width: 100%;
  height: 100%;
  min-height: 0;
  position: relative;
}

.col-2 {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.discards {
  position: absolute;
  left: 16px;
  top: 36vh;
  transform: translateY(-50%);
  z-index: 100;
  justify-content: center;
  gap: 4vh;
  padding: 0;
}

.cards {
  width: 100%;
  height: 30%;

  display: flex;
  column-gap: 5px;
  align-items: center;
  justify-content: center;
}

.board .col-8 {
  padding-left: 0;
  padding-right: 0;
  width: 100%;
  position: absolute;
  left: 49.5vw;
  top: 33vh;
  transform: translate(-50%, -50%);
  height: 95%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: center;
}
</style>
