package org.metacorp.mindbug.utils;

import org.metacorp.mindbug.dto.ws.WsGameEvent;
import org.metacorp.mindbug.exception.GameStateException;
import org.metacorp.mindbug.exception.WebSocketException;
import org.metacorp.mindbug.model.Game;
import org.metacorp.mindbug.model.ai.AiPlayerTurnAction;
import org.metacorp.mindbug.model.card.CardInstance;
import org.metacorp.mindbug.model.choice.AbstractChoice;
import org.metacorp.mindbug.model.choice.BlockChoice;
import org.metacorp.mindbug.model.effect.EffectTiming;
import org.metacorp.mindbug.model.effect.EffectsToApply;
import org.metacorp.mindbug.model.player.AiPlayer;
import org.metacorp.mindbug.model.player.Player;
import org.metacorp.mindbug.service.GameService;
import org.metacorp.mindbug.service.game.ActionService;
import org.metacorp.mindbug.service.game.AttackService;
import org.metacorp.mindbug.service.game.ChoiceService;
import org.metacorp.mindbug.service.game.PlayCardService;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class AiUtils {

    public static void processGameEvent(Player player, WsGameEvent gameEvent, GameService gameService) {
        Game game = gameService.findById(gameEvent.getState().getUuid());
        AiPlayer aiPlayer = (AiPlayer) player;

        try {
            switch (gameEvent.getType()) {
                case NEW_TURN, STATE -> resolveTurn(game, aiPlayer);
                case CARD_PICKED -> resolveMindbug(game, aiPlayer);
                case WAITING_ATTACK_RESOLUTION -> resolveAttack(game, aiPlayer);
                case CHOICE -> resolveChoice(game, aiPlayer);
                default -> {
                    // Nothing to do
                }
            }
        } catch (GameStateException | WebSocketException e) {
            game.getLogger().error("Unable to process AI player game event", e);
            // TODO Probably a blocking issue
        }
    }

    /**
     * Resolve a game turn
     *
     * @param game the current game
     * @throws GameStateException if the game reaches an inconsistant state
     */
    private static void resolveTurn(Game game, AiPlayer currentPlayer) throws GameStateException, WebSocketException {
        List<CardInstance> attackCards = currentPlayer.getBoard().stream().filter(CardInstance::isAbleToAttack).toList();
        List<CardInstance> actionCards = currentPlayer.getBoard().stream().filter(card -> !card.getEffects(EffectTiming.ACTION).isEmpty()).toList();

        AiPlayerTurnAction action = currentPlayer.getResolver().getTurnAction(attackCards, actionCards, game);
        switch (action.getType()) {
            case PLAY -> PlayCardService.pickCard(action.getTarget(), game);
            case ACTION -> ActionService.resolveAction(action.getTarget(), game);
            case ATTACK -> AttackService.declareAttack(action.getTarget(), game);
            default -> {
                // Should not happen
            }
        }
    }

    /**
     * Resolve mindbug choice
     *
     * @param game     the current game state
     * @param aiPlayer the current AI player
     * @throws GameStateException if an error occurs during the game execution
     * @throws WebSocketException if an error occurs during WebSocket message sending
     */
    private static void resolveMindbug(Game game, AiPlayer aiPlayer) throws GameStateException, WebSocketException {
        boolean shouldMindbug = aiPlayer.getResolver().shouldMindbug(game, aiPlayer);
        ChoiceService.resolveChoice(shouldMindbug, game);
    }

    /**
     * Resolve the current choice
     *
     * @param game the current game
     * @throws GameStateException if an error occurs during the game execution
     */
    public static void resolveChoice(Game game, AiPlayer aiPlayer) throws GameStateException, WebSocketException {
        Logger logger = game.getLogger();

        AbstractChoice<?> choice = game.getChoice();
        if (choice == null) {
            throw new GameStateException("No choice to be resolved by AI player");
        } else {
            logger.debug("Resolving {} choice...", choice.getType().name());

            switch (choice.getType()) {
                case SIMULTANEOUS -> {
                    EffectsToApply chosenEffect = aiPlayer.getResolver().chooseSimultaneousEffect(game);
                    ChoiceService.resolveChoice(chosenEffect.getCard().getUuid(), game);
                }
                case TARGET -> {
                    List<CardInstance> chosenTargets = aiPlayer.getResolver().chooseTargets(game);
                    ChoiceService.resolveChoice(chosenTargets.stream().map(CardInstance::getUuid).toList(), game);
                }
                case HUNTER -> {
                    CardInstance chosenTarget = aiPlayer.getResolver().chooseHunterTarget(game);
                    ChoiceService.resolveChoice(chosenTarget == null ? null : chosenTarget.getUuid(), game);
                }
                case FRENZY -> ChoiceService.resolveChoice(aiPlayer.getResolver().shouldAttackAgain(game), game);
                case BOOLEAN -> ChoiceService.resolveChoice(aiPlayer.getResolver().resolveBooleanChoice(game), game);
                case MINDBUG -> ChoiceService.resolveChoice(aiPlayer.getResolver().shouldMindbug(game, aiPlayer), game);
                case BLOCK -> resolveAttack(game, aiPlayer);
                default -> {
                    // Should not happen
                }
            }
        }
    }

    /**
     * Resolve an attack in a manual/automatic game
     *
     * @param game the current game
     * @throws GameStateException if an error occurs during the game execution
     */
    private static void resolveAttack(Game game, AiPlayer aiPlayer) throws GameStateException, WebSocketException {
        // Update choice status as we don't want to process it twice
        BlockChoice blockChoice = (BlockChoice) game.getChoice();
        blockChoice.setEventSent(true);

        // Choose a blocker from the available ones
        List<CardInstance> availableBlockers = blockChoice.getBlockersMap().get(aiPlayer);
        CardInstance chosenBlocker = aiPlayer.getResolver().chooseBlocker(new ArrayList<>(availableBlockers), game);

        // Resolve block choice
        ChoiceService.resolveChoice(chosenBlocker == null ? null : chosenBlocker.getUuid(), game);
    }
}
