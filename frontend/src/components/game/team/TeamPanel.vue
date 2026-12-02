<script setup lang="ts">
import BoardTeam from "@/components/game/team/BoardTeam.vue";
import TeamDetails from "@/components/game/players/TeamDetails.vue";
import Hand from "@/components/game/cards/Hand.vue";
import {ref, Ref} from "vue";
import DiscardModal from "@/components/game/discard/DiscardModal.vue";
import DiscardPile from "@/components/game/discard/DiscardPile.vue";

interface Props {
  gameState: GameStateInterface;
  selectedCard?: SelectedCardInterface;
  pickedCard?: CardInterface;
  attackingCard?: CardInterface;
  onCardSelected: (card: CardInterface, location: "Board" | "Hand") => void;
  onActionButtonClick: (actionLabel: BoardButtonsEvent) => void;
  onCardPreview: (card: CardInterface) => void;

  settingsTooltip: string;

  onSettingsButtonClick: () => void;
}

const props = defineProps<Props>();
const emit = defineEmits(['button-clicked']);

const discardModalData: Ref<CardInterface[]> = ref([]);
const isDiscardModalVisible: Ref<boolean> = ref(false);
const discardType: Ref<"enemy" | "ally" | "self"> = ref("self");
const discardPlayerName: Ref<string> = ref("");

function displayDiscardModal(cards: CardInterface[], type: "enemy" | "ally" | "self", playerName: string) {
  discardModalData.value = cards;
  discardType.value = type;
  discardPlayerName.value = playerName;
  isDiscardModalVisible.value = true;
}

function closeModal() {
  isDiscardModalVisible.value = false;
}
</script>

<template>
  <div class="container-fluid game">
    <!-- TOP ROW -->
    <div class="top-row">
      <div class="discard top-left-discard">
        <discard-pile :cards="gameState.opponents[0].discard"
                      @clicked="displayDiscardModal(gameState.opponents[0].discard, 'enemy',gameState.opponents[0].name)"
                      position="bottom" isTeam/>
      </div>
      <div class="hand top-hand-left">
        <hand :cards="gameState.opponents[0].hand" visibility="enemy" :selected-card="selectedCard"/>
      </div>

      <team-details
          class="team-details top-team"
          :teamLife="gameState.opponents[0].lifePoints"
          :ally="gameState.opponents[0]"
          :player="gameState.opponents[1]"
          :isEnemy=true

          :game-state="gameState"
          :picked-card="pickedCard"
          :attacking-card="attackingCard"
          :selected-card="selectedCard"
          :settings-tooltip="settingsTooltip"
          @button-clicked="onActionButtonClick($event)"
          :on-settings-button-click="onSettingsButtonClick"
      />

      <div class="hand top-hand-right">
        <hand :cards="gameState.opponents[1].hand" visibility="enemy" :selected-card="selectedCard"/>
      </div>
      <div class="discard top-right-discard">
        <discard-pile :cards="gameState.opponents[1].discard"
                      @clicked="displayDiscardModal(gameState.opponents[1].discard, 'enemy',gameState.opponents[1].name)"
                      position="bottom" isTeam/>
      </div>
    </div>

    <!-- BOARD (MIDDLE) -->
    <div class="board-area">
      <board-team
          :game-state="gameState"
          :selected-card="selectedCard"
          :attacking-card="attackingCard"
          @card-selected="onCardSelected($event, 'Board')"
          @card-preview="onCardPreview($event)"
      />
    </div>

    <!-- BOTTOM ROW -->
    <div class="bottom-row">

      <div class="discard bottom-left-discard">
        <discard-pile :cards="(gameState.ally as PlayerInterface).discard"
                      @clicked="displayDiscardModal((gameState.ally as PlayerInterface).discard, 'ally', (gameState.ally as PlayerInterface).name)"
                      position="top" isTeam/>
      </div>
      <div class="hand bottom-hand-left">
        <hand :cards="(gameState.ally as PlayerInterface).hand" visibility="ally" :selected-card="selectedCard"/>
      </div>

      <team-details
          class="team-details bottom-team"
          :teamLife="gameState.player.lifePoints"
          :ally="gameState.ally as PlayerInterface"
          :player="gameState.player"
          :isEnemy=false

          :game-state="gameState"
          :picked-card="pickedCard"
          :attacking-card="attackingCard"
          :selected-card="selectedCard"
          :settings-tooltip="settingsTooltip"
          @button-clicked="onActionButtonClick($event)"
          :on-settings-button-click="onSettingsButtonClick"
      />

      <div class="hand bottom-hand-right">
        <hand :cards="gameState.player.hand" visibility="self" :selected-card="selectedCard"
              @card-selected="onCardSelected($event, 'Hand')"
              @card-preview="onCardPreview($event)"/>
      </div>
      <div class="discard bottom-right-discard">
        <discard-pile :cards="gameState.player.discard"
                      @clicked="displayDiscardModal(gameState.player.discard, 'self', gameState.player.name)"
                      position="top" isTeam/>
      </div>
    </div>
  </div>

  <discard-modal
      v-if="isDiscardModalVisible"
      :cards="discardModalData"
      :type="discardType"
      :playerName="discardPlayerName"
      @closeModal="closeModal()"
  />
</template>

<style scoped>
.game {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  overflow: hidden;

  background-image: url("../../../assets/playmats/default.png");
  background-size: cover;
}

/* ROWS */

.top-row,
.bottom-row {
  position: relative;
  height: 18vh;
  width: 100%;

  display: flex;
  align-items: center;
  justify-content: space-between;

}

/* BOARD */

.board-area {
  flex: 1;

  display: flex;
  justify-content: center;
  align-items: center;
}

/* HANDS */

.hand {
  flex: 1;
  height: 100%;

  margin: 0 10px;

  display: flex;
  justify-content: center;
  align-items: center;

  z-index: 1;
}

.bottom-hand-right,
.bottom-hand-left {
  transform: translateY(-40%);
}

.bottom-hand-right :deep(.card-wrapper.bottom-card:hover) {
  transform: translateY(-55%) scale(1.6);
  z-index: 5;
}

.bottom-hand-right :deep(.card-wrapper.bottom-card.selected) {
  transform: translateY(-57%) scale(1.7);
  z-index: 10;
}

.bottom-hand-left :deep(.card-wrapper.bottom-card:hover),
.bottom-hand-left :deep(.card-wrapper.bottom-card.selected) {
  transform: translateY(30%) scale(1.1);
  box-shadow: none;
  z-index: 1;
}

.top-hand-left,
.top-hand-right {
  transform: translateY(65%);
}

/* TEAM DETAILS */

.team-details {
  position: absolute;

  width: 100%;
  height: 13vh;

  display: flex;
  justify-content: center;
  align-items: center;

  z-index: 2;

  pointer-events: none;
}

.team-details * {
  pointer-events: auto;
}

.top-team {
  top: 0;
}

.bottom-team {
  bottom: 0;
}

/* DISCARD */

.discard {
  position: absolute;

  width: 8vw;
  height: 11vw;
  z-index: 3;


  display: flex;
  align-items: center;
  justify-content: center;
}

.top-left-discard {
  top: 50%;
  transform: translateY(-40%);
}

.top-right-discard {
  right: 0;
  top: 50%;
  transform: translateY(-40%);
}

.bottom-left-discard {
  top: 50%;
  transform: translateY(-60%);
}

.bottom-right-discard {
  right: 0;
  top: 50%;
  transform: translateY(-60%);
}
</style>
