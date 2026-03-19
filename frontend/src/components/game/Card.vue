<script setup lang="ts">
import {computed} from "vue";
import {getCardAlt, getCardImage} from "@/shared/CardUtils";
import {useI18n} from "vue-i18n";

const {t} = useI18n();

// Declare the interface for the data given by the parent component
interface Props {
  card?: CardInterface | LightCardInterface

  context: 'player-hand' | 'opponent-hand' | 'player-board' | 'opponent-board' | 'board' | 'discard-modal' | 'discard-pile' | 'choice-modal' | 'sets-details' | 'sets-creator'
  visibility: 'self' | 'ally' | 'enemy'
  
  selected?: boolean
  attacking?: boolean
  clickable?: boolean
}

// Define props and emits
const props = defineProps<Props>()
const emit = defineEmits(['click', 'preview'])

// to get the keyword Icons
const keywordIcons: Record<string, string> = {
  FRENZY: new URL('@/assets/cards/KeywordIcons/FRENZY.png', import.meta.url).href,
  HUNTER: new URL('@/assets/cards/KeywordIcons/HUNTER.png', import.meta.url).href,
  POISONOUS: new URL('@/assets/cards/KeywordIcons/POISONOUS.png', import.meta.url).href,
  SNEAKY: new URL('@/assets/cards/KeywordIcons/SNEAKY.png', import.meta.url).href,
  TOUGH: new URL('@/assets/cards/KeywordIcons/TOUGH.png', import.meta.url).href,
}

const cardName = computed(() => {
  const key = `cards.${props.card?.id}.name`
  const translated = t(key)

  return translated !== key ? translated : t("card_preview.unknown_card")
})

const displayKeywords = computed(() => {
  if (!props.card?.keywords) {
    return []
  } else {
    return props.card.keywords
        .filter(keyword => keywordIcons[keyword])
        .map(keyword => ({
          key: t('cards.keywords.' + keyword),
          icon: keywordIcons[keyword]
        }))
  }
})


// To know if the power is modified
const isPowerModified = computed(() => {
  if (props.card) {
    const basePower = (props.card as CardInterface)?.basePower
    return basePower && props.card.power !== basePower
  } else {
    return false;
  }
})

const displayedPower = computed(() => {
  if (props.card) {
    return ['discard-modal', 'discard-pile'].includes(props.context)
        ? (props.card as CardInterface).basePower
        : props.card.power
  }
})

// Determine the CSS classes for the card based on its context and state
const cardClasses = computed(() => ({
  'bottom-card': props.context === 'player-hand',
  'opponent-hand': props.context === 'opponent-hand',
  'board-card': props.context === 'board',
  'player-board': props.context === 'player-board',
  'opponent-board': props.context === 'opponent-board',
  'discard-modal': props.context === 'discard-modal',
  'discard-pile': props.context === 'discard-pile',
  'sets-creator': props.context === 'sets-creator',
  'sets-details': props.context === 'sets-details',
  'selected': props.selected,
  'attacking': props.attacking,
  'clickable': props.clickable,
  'TOUGH': (props.context === 'player-board' || props.context === 'opponent-board') && props.card?.keywords?.includes('TOUGH') && (props.card as CardInterface).stillTough
}))

// Determine if the power overlay should be shown on the opponent's hand
const showOverlay = computed(() => {
  const isHand =
    props.context === 'player-hand' ||
    props.context === 'opponent-hand'

  if (!isHand) return true

  return props.visibility === 'self'
});

// Determine if the card should be shown
const isHidden = computed(() => {
  const isHand =
    props.context === 'player-hand' ||
    props.context === 'opponent-hand'

  if (!isHand) return false

  return props.visibility !== 'self'
})

const cardImage = computed(() => {
  if (isHidden.value) {
    return new URL('@/assets/cards/back.png', import.meta.url).href
  }
  return getCardImage(props.card)
})
</script>

<template>
  <div
      class="card-wrapper"
      :class="cardClasses"
      @click="clickable && emit('click', card)"
      @contextmenu.prevent.stop="context !== 'opponent-hand' && emit('preview', card)"
  >
    <!-- Card image -->
    <img :src="getCardImage(card?.id)" :alt="t(getCardAlt(card))" class="card-image" draggable="false"
         @contextmenu.prevent/>

    <div v-if="showOverlay" class="title-banner">
      <div class="title-text">{{ cardName }}</div>
    </div>
    <div v-if="showOverlay && displayKeywords.length" class="keywords-row">
      <div v-for="keyword in displayKeywords" :key="keyword.key" class="keyword-badge">
        <img :src="keyword.icon" :alt="keyword.key" class="keyword-icon"/>
        <div class="keyword-tooltip">{{ keyword.key }}</div>
      </div>
    </div>

    <!-- Description Box -->
    <div v-if="showOverlay" class="description-box">
      <div class="description-text" v-html="t('cards.'+ props.card?.id + '.description')"></div>
    </div>

    <!-- Overlay power -->
    <div v-if="showOverlay" class="power-overlay"
         :class="{ 'modified-power': isPowerModified && context !== 'discard-modal' && context !== 'discard-pile' }">
      <transition name="power-slide" mode="out-in">
        <span :key="displayedPower">{{ displayedPower }}</span>
      </transition>
    </div>
  </div>
</template>


<style scoped>

/* #############################################  General card  ############################################# */

/* General card styling */
.card-wrapper {
  position: relative;
  width: 9.5vw;
  height: 13.5vw;

  transition: transform 0.25s cubic-bezier(.2, .8, .2, 1),
  box-shadow 0.25s ease,
  border 0.2s ease;
}

.card-wrapper.sets-details {
  width: 15vw;
  height: 20vw;

  .description-text {
    font-size: 1.1em;
  }

  .title-text {
    font-size: 1.3em;
    letter-spacing: 1px;
  }

  .power-overlay {
    font-size: 1.6em;
  }
}

.card-wrapper.sets-creator {
  width: 10vw;
  height: 14vw;

  .description-text {
    font-size: 0.9em;
  }

  .title-text {
    font-size: 1.1em;
  }

  .power-overlay {
    font-size: 1.6em;
  }
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 2px 2px 5px rgba(0, 0, 0, 0.2);
}

.card-wrapper.opponent-board:hover,
.card-wrapper.player-board:hover,
.card-wrapper.discard-modal:hover {
  transform: scale(1.07);
}

/* Opponent hand styling */
.card-wrapper.opponent-hand {
  transform: translateY(-50%);
  opacity: 0.95;
}

/* Selected and attacking card styling */
.card-wrapper.selected {
  border-radius: 13px;
  border: 4px solid #4ade80;
  box-shadow: 0 0 20px #4ade8088, 0 0 40px #4ade8044;
  animation: pulse-green 1.5s ease-in-out infinite;
}

@keyframes pulse-green {
  0%, 100% {
    box-shadow: 0 0 20px #4ade8088, 0 0 40px #4ade8044;
  }
  50% {
    box-shadow: 0 0 30px #4ade80bb, 0 0 60px #4ade8066;
  }
}

.card-wrapper.attacking {
  border-radius: 14px;
  border: 4px solid #ff1e1e;

  animation: pulse-red 1.5s ease-in-out infinite;
  z-index: 15;
}

@keyframes pulse-red {
  0%, 100% {
    box-shadow: 0 0 10px #ff0000, 0 0 20px #ff000088, 0 0 40px #ff000044;
  }
  50% {
    box-shadow: 0 0 25px #ff0000, 0 0 50px #ff0000cc, 0 0 80px #ff000088;
  }
}

/* Card attacking direction */
.card-wrapper.player-board.attacking {
  transform: translateY(-15px);
  z-index: 100;
}

.card-wrapper.opponent-board.attacking {
  transform: translateY(15px);
  z-index: 100;
}

.card-wrapper.clickable {
  cursor: pointer;
}

.card-wrapper.clickable > * {
  pointer-events: none;
}

.card-wrapper.player-board.clickable,
.card-wrapper.opponent-board.clickable,
.card-wrapper.board-card.clickable {
  z-index: 100;
}

.card-wrapper.TOUGH {
  position: relative;
  overflow: hidden;
}

/* #############################################  POWER card  ############################################# */

/* Modified power styling */
.power-overlay.modified-power {
  color: rgb(255, 217, 0);
  text-shadow: 0 0 6px rgba(255, 215, 0, 0.8);
}

/* Power overlay */
.power-overlay {
  position: absolute;
  top: 4%;
  left: 6%;

  width: 19%;
  height: 13%;

  background: #512134;
  color: #fefcfe;
  font-size: clamp(0.5rem, 1vw, 1rem);

  display: flex;
  align-items: center;
  justify-content: center;

  border-radius: 50%;
  border: 2px solid #ac3f69;
  overflow: hidden;
}

.power-overlay span {
  font-weight: bold;
}

.power-slide-leave-active,
.power-slide-enter-active {
  transition: all 0.25s ease-out;
}

.power-slide-leave-to {
  transform: translateY(100%);
  opacity: 0;
}

.power-slide-enter-from {
  transform: translateY(-100%);
  opacity: 0;
}


/* #############################################  Title/description card  ############################################# */

.title-banner {
  position: absolute;
  top: 4.5%;
  left: 7%;
  width: 88%;
  height: 11%;

  background: #2c2f3a;
  border: 1px solid #f0a23a;
  border-radius: 2vw;

  display: flex;
  align-items: center;
  justify-content: center;
  padding-left: 15%;

  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.4);
}

.title-text {
  font-family: "ZalamanderCaps";
  font-weight: bold;
  font-size: 0.90em;
  text-align: center;
  letter-spacing: 0.5px;
  color: white;
  line-height: 0.8;
}

/* Area of card description */
.description-box {
  position: absolute;
  bottom: 5%;
  left: 5%;
  width: 90%;
  height: 28%;

  background: rgba(25, 30, 40, 0.95);
  border: 1px solid #f0a23a;
  border-radius: 20px;

  padding: 5%;
  box-sizing: border-box;

  display: flex;
  flex-direction: column;
  justify-content: center;
  overflow: hidden;

  color: white;
}

.description-text {
  font-size: 0.85em;
  line-height: 1.1;
  text-align: center;
}
</style>
