package org.metacorp.mindbug.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.DeploymentException;
import org.metacorp.mindbug.dto.GameStateDTO;
import org.metacorp.mindbug.dto.ws.WsGameEvent;
import org.metacorp.mindbug.dto.ws.WsGameEventType;
import org.metacorp.mindbug.exception.WebSocketException;
import org.metacorp.mindbug.mapper.GameStateMapper;
import org.metacorp.mindbug.model.Game;

import java.io.IOException;
import java.net.URISyntaxException;
import java.text.MessageFormat;

/**
 * Service to initialize and send event to a GameWebSocket
 */
public class WebSocketService {

    private static final String GAME_WS_URI = "ws://localhost:8080/ws/game/";

    /**
     * Initialize the connection to the GameWebSocket
     *
     * @param game the current game
     */
    public static void initGameChannel(Game game) {
        try {
            // Create a WebSocket so the game is initialized
            GameWebSocketClient client = new GameWebSocketClient(GAME_WS_URI + game.getUuid());
            game.setWsClient(client);
            game.setWebSocketUp(true);
        } catch (IOException | URISyntaxException | DeploymentException e) {
            game.getLogger().warn("Unable to join WS : WS communication is disabled", e);
            game.setWebSocketUp(false);
        }
    }

    /**
     * Send an event containing the ID of the newly created game
     *
     * @param oldGame the old game
     * @param newGame the new game
     * @throws WebSocketException if an error occurred while sending game event through WebSocket
     */
    public static void sendRematchEvent(Game oldGame, Game newGame) throws WebSocketException {
        if (oldGame.isWebSocketUp()) {
            GameStateDTO lightGameDto = new GameStateDTO();
            lightGameDto.setUuid(newGame.getUuid());

            try {
                sendGameEvent(WsGameEventType.REMATCH, lightGameDto, oldGame);
            } finally {
                // Close the old game WebSocket client as it won't be used anymore
                if (oldGame.getWsClient() != null) {
                    try {
                        oldGame.getWsClient().close();
                    } catch (IOException ioe) {
                        oldGame.getLogger().error("Unexpected error while closing WebSocket client", ioe);
                    }
                }
            }
        }
    }

    /**
     * Send an event to the GameWebSocket related to the current game
     *
     * @param eventType the event type
     * @param game      the current game
     * @throws WebSocketException if an error occurred while sending game event through WebSocket
     */
    public static void sendGameEvent(WsGameEventType eventType, Game game) throws WebSocketException {
        if (game.isWebSocketUp()) {
            sendGameEvent(eventType, GameStateMapper.fromGame(game), game);

            if (eventType == WsGameEventType.CHOICE) {
                game.getChoice().setEventSent(true);
            }
        }
    }

    /**
     * Send a WebSocket event
     *
     * @param eventType    the event type
     * @param eventMessage the event message as a GameStateDTO
     * @param game the current game (required for logger and WS client)
     * @throws WebSocketException if an error occurred while sending event through WebSocket
     */
    private static void sendGameEvent(WsGameEventType eventType, GameStateDTO eventMessage, Game game) throws WebSocketException {
        boolean eventSent = false;
        int retriesCount = 0;

        while (!eventSent) {
            try {
                GameWebSocketClient client = game.getWsClient();
                if (client == null || !client.isConnected()) {
                    client = new GameWebSocketClient(GAME_WS_URI + game.getUuid());
                    game.setWsClient(client);
                }

                WsGameEvent event = new WsGameEvent(eventType, eventMessage);
                client.sendMessage(new ObjectMapper().writeValueAsString(event));
                eventSent = true;
            } catch (IOException | URISyntaxException | DeploymentException e) {
                if (retriesCount == 3) {
                    String errorMessage = MessageFormat.format("Error while sending game event {0}", eventType.name());
                    throw new WebSocketException(errorMessage, e);
                } else {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        game.getLogger().error("Unexpected error while waiting for WS event retry", ie);
                    }

                    retriesCount++;
                    System.err.println("Retrying sending game event " + eventType.name() + " (" + retriesCount + "/3)");
                }
            }
        }
    }
}
