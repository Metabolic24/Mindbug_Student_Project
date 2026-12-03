<script setup lang="ts">

// Declare the interface for the data given by the parent component
import {useI18n} from "vue-i18n";
import EndGamePlayerSummary from "@/components/game/end-game/EndGamePlayerSummary.vue";
import {computed} from "vue";
import {rematch} from "@/shared/RestService";

const {t} = useI18n();

interface Props {
  game: GameStateInterface
  winners: string[]
  isRevengeButtonDisplayed: boolean
}

const props = defineProps<Props>()

const revengeButtonLabel = computed(() => {
  const revengeLabel = t("modal.end_game.revenge_button")
  if (props.game.offline) {
    return revengeLabel
  } else {
    const max = props.game.duel ? 2 : 4;
    return `${revengeLabel} (${props.game.rematchCount}/${max})`
  }
})

const isPlayerWinner = computed(() => {
  return props.winners.includes(props.game.player.uuid)
})

const title = computed(() => {
  if (isPlayerWinner) {
    return t("modal.end_game.title.victory")
  } else {
    return t("modal.end_game.title.defeat")
  }
})

const subTitle = computed(() => {
  if (isPlayerWinner) {
    return t("modal.end_game.subTitle.victory")
  } else {
    return t("modal.end_game.subTitle.defeat")
  }
})

const titleClasses = computed(() => {
  if (isPlayerWinner) {
    return "endgame-title text-victory"
  } else {
    return "endgame-title text-defeat"
  }
})

async function onRevengeClick() {
  await rematch(props.game.uuid, props.game.player.uuid)
}

</script>

<template>
  <div class="endgame-modal">
    <h2 :class="titleClasses">
      {{ title }}
    </h2>
    <p class="endgame-subtitle">
      {{ subTitle }}
    </p>

    <div class="endgame-players">
      <end-game-player-summary :player="game.player"
                               :is-winner="winners.includes(game.player.uuid)"></end-game-player-summary>
      <end-game-player-summary v-if="game.ally" :player="game.ally"
                               :is-winner="winners.includes(game.ally.uuid)"></end-game-player-summary>
      <end-game-player-summary v-for="opponent in game.opponents" :key="opponent.uuid"
                               :player="opponent"
                               :is-winner="winners.includes(opponent.uuid)"></end-game-player-summary>
    </div>

    <div class="endgame-actions">
      <button type="button" class="endgame-leave-btn" @click="$router.push({name: t('router.home')})">
        {{ t("modal.end_game.leave_button") }}
      </button>
      <button v-if="isRevengeButtonDisplayed" type="button"
              class="endgame-revenge-btn revenge-active-count"
              @click="onRevengeClick"
              :disabled="game.player.rematch">
        {{ revengeButtonLabel }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.text-victory {
  color: #22c55e;
}

.text-defeat {
  color: #ef4444;
}

.endgame-modal {
  background: rgba(15, 23, 42, 0.98);
  padding: 2.5rem 3rem;
  border-radius: 16px;
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.6);
  max-width: 700px;
  width: 90%;
  text-align: center;
  color: #f9fafb;
}

.endgame-title {
  font-size: 2.4rem;
  margin-bottom: 0.25rem;
}

.endgame-subtitle {
  margin-bottom: 1.5rem;
  opacity: 0.85;
}

.endgame-players {
  display: flex;
  justify-content: center;
  gap: 2rem;
  margin-bottom: 2rem;
  flex-wrap: wrap;
}

.endgame-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  justify-content: center;
  align-items: center;
}

.endgame-leave-btn {
  padding: 0.6rem 2rem;
  border-radius: 999px;
  border: none;
  cursor: pointer;
  font-weight: 600;
  font-size: 1rem;
  color: #fff;
  background: #dc2626;
  transition: background 0.2s, transform 0.1s;
}

.endgame-leave-btn:hover {
  background: #b91c1c;
  transform: translateY(-1px);
}

.endgame-leave-btn:active {
  transform: translateY(0);
}

.endgame-revenge-btn {
  padding: 0.6rem 2rem;
  border-radius: 999px;
  border: 2px solid #fbbf24;
  cursor: pointer;
  font-weight: 600;
  font-size: 1rem;
  color: #fef3c7;
  background: rgba(251, 191, 36, 0.12);
  transition: background 0.2s, transform 0.1s, box-shadow 0.25s;
}

.endgame-revenge-btn:hover:enabled {
  background: rgba(251, 191, 36, 0.22);
  transform: translateY(-1px);
}

.endgame-revenge-btn.revenge-active-count {
  box-shadow: 0 0 0 3px rgba(251, 191, 36, 0.45);
}
</style>