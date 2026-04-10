<script setup lang="ts">
import {Store, useStore} from "vuex";
import {useRouter} from "vue-router";
import {computed, onUnmounted, Ref, ref} from "vue";
import GameSettingsModal from "@/components/home/GameSettingsModal.vue";
import {startOfflineGame} from "@/shared/RestService";
import {useI18n} from "vue-i18n";

const {t} = useI18n();

// Retrieve VueX store to get player data
const store: Store<AppState> = useStore()
// Retrieve VueRouter to change the current route when a game is found
const router = useRouter()

// Should the game settings modal be visible or not
const isModalVisible: Ref = ref(false);

// Computed value for search button label
const searchLabel = computed(() => {
  let suffix = searchDisabled.value ? "searching" : "play"
  return "home.search_button." + suffix
})

// Declare boolean to disable search button when search is already running
const searchDisabled: Ref = ref(false);

// Declare a WebSocket connection that will be automatically closed at unmount
let wsConnection: WebSocket;

onUnmounted(() => {
  if (wsConnection) {
    wsConnection.close();
  }
})

// Triggered when search button is clicked
function searchGame(settings: GameSettingsInterface) {
  isModalVisible.value = false;
  searchDisabled.value = true;

  if (settings.offline) {
    startOfflineGame(store.state.playerData?.uuid, settings.sets[0], settings.level)
        .then(gameId => {
          // Change route to 'Game' one as the server created an offline game
          router.push({name: t('router.game'), query: {gameId, mode: settings.mode}});
        })
        .finally(() => {
          // In any way, reset button value
          searchDisabled.value = false;
        })
  } else {
    // Connect to 'join' WebSocket so the server can detect that the player is looking for a game
    wsConnection = new WebSocket("ws://localhost:8080/ws/join?playerId=" + store.state.playerData?.uuid + "&playerName=" + store.state.playerData?.name + "&sets=" + settings.sets.join(","));
    wsConnection = new WebSocket(
        "ws://localhost:8080/ws/join"
        + "?playerId=" + store.state.playerData?.uuid
        + "&playerName=" + store.state.playerData?.name
        + "&sets=" + settings.sets.join(",")
        + "&mode=" + settings.mode
    );
    wsConnection.onmessage = (event: MessageEvent<string>) => {
      // Change route to 'Game' one as the server found a game
      router.push({name: t('router.game'), query: {gameId: event.data, mode: settings.mode}});

      // Close the WS connection and enable the search button (even if we are no more in the 'Home' route)
      wsConnection.close()
      searchDisabled.value = false;
    }

    wsConnection.onerror = _ => {
      //TODO Améliorer la gestion d'erreurs
      alert("Connexion perdue avec le serveur")
      searchDisabled.value = false;
      wsConnection.close()
    }
  }
}

function displayModal() {
  isModalVisible.value = true;
}
</script>

<template>
  <button class="styled-button" @click="displayModal()" :disabled="searchDisabled">{{ t(searchLabel) }}</button>
  <game-settings-modal v-if="isModalVisible" @button-clicked="searchGame($event)"></game-settings-modal>
</template>

<style scoped>

</style>
