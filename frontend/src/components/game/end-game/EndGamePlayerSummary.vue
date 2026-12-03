<script setup lang="ts">
import {computed} from "vue";
import {useI18n} from "vue-i18n";

const {t} = useI18n();

interface Props {
  player: PlayerInterface
  isWinner: boolean
}

const props = defineProps<Props>()

const labelClasses = computed(() => {
  if (props.isWinner) {
    return "endgame-role text-victory"
  } else {
    return "endgame-role text-defeat"
  }
})

const labelValue = computed(() => {
  if (props.isWinner) {
    return t("modal.end_game.title.victory")
  } else {
    return t("modal.end_game.title.defeat")
  }
})

// Get avatar picture for end game modal
function getAvatar(name?: string) {
  const fileName = name ? `${name}.jpg` : "default.jpg"
  return new URL(`../../../assets/avatars/${fileName}`, import.meta.url).toString()
}

function onAvatarError(event: Event) {
  const img = event.target as HTMLImageElement
  const fallback = getAvatar()

  if (img && img.src !== fallback) {
    img.src = fallback
  }
}

</script>

<template>
  <div class="endgame-player">
    <img class="endgame-avatar" :alt="t('modal.end_game.avatar')" draggable="false"
         :src="getAvatar(player?.name)" @error="onAvatarError">
    <div class="endgame-name">{{ player.name }}</div>
    <div class="endgame-hp">{{ player.lifePoints }} {{ t("modal.end_game.health") }}</div>
    <div :class="labelClasses">{{ labelValue }}</div>
  </div>
</template>

<style scoped>
.text-victory {
  color: #22c55e;
}

.text-defeat {
  color: #ef4444;
}

.endgame-role {
  margin-top: 0.5rem;
  font-size: 0.85rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  opacity: 0.8;
}

.endgame-player {
  background: rgba(15, 23, 42, 0.9);
  border-radius: 12px;
  padding: 1rem 1.5rem;
  min-width: 180px;
}

.endgame-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #fbbf24;
  margin-bottom: 0.5rem;
}

.endgame-name {
  font-weight: 700;
  font-size: 1.1rem;
}

.endgame-hp {
  margin-top: 0.25rem;
  font-size: 0.95rem;
}
</style>