package org.metacorp.mindbug.model.player;

import lombok.Data;
import org.metacorp.mindbug.dto.player.PlayerLightDTO;
import org.metacorp.mindbug.model.card.CardInstance;
import org.metacorp.mindbug.model.card.CardKeyword;
import org.metacorp.mindbug.model.effect.EffectTiming;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Class that describes a player data
 */
@Data
public class Player {

    private static final int MAX_HAND_SIZE = 5;

    private UUID uuid;

    private String name;
    private Team team;
    private boolean rematch;

    private List<CardInstance> hand;
    private List<CardInstance> board;
    private List<CardInstance> drawPile;
    private List<CardInstance> discardPile;
    private int mindBugs;

    private Set<EffectTiming> disabledTiming;

    public Player(PlayerLightDTO playerData) {
        this.uuid = playerData.getUuid();
        this.name = playerData.getName();

        hand = new ArrayList<>();
        board = new ArrayList<>();
        discardPile = new ArrayList<>();
        drawPile = new ArrayList<>();
        disabledTiming = new HashSet<>();
        mindBugs = 2;
    }

    public boolean hasMindbug() {
        return mindBugs > 0;
    }

    public void useMindbug() {
        mindBugs--;
    }

    public boolean canTrigger(EffectTiming timing) {
        return !this.disabledTiming.contains(timing);
    }

    public void disableTiming(EffectTiming timing) {
        this.disabledTiming.add(timing);
    }

    public void drawX(int cardsToDraw) {
        while (cardsToDraw != 0 && !drawPile.isEmpty()) {
            hand.add(drawPile.removeFirst());
            cardsToDraw--;
        }
    }

    public void addCardToBoard(CardInstance card) {
        hand.remove(card);
        board.add(card);
    }

    public void addCardToDiscardPile(CardInstance card) {
        addCardToDiscardPile(card, false);
    }

    public void addCardToDiscardPile(CardInstance card, boolean isEvolutionCard) {
        board.remove(card);
        card.hardReset();

        if (isEvolutionCard) {
            discardPile.add(card.getInitialCard());
            card.setOwner(null);
        } else {
            discardPile.add(card);
        }
    }

    public List<Player> getOpponents(List<Player> players) {
        // filter players to get opponents (players with different team)
        return players.stream().filter(player -> !player.getTeam().equals(team)).collect(Collectors.toList());
    }

    public Player getAlly(List<Player> players) {
        return players.stream().filter(player -> player.getTeam().equals(team) && !player.getUuid().equals(uuid)).findFirst().orElse(null);
    }

    public void refresh(boolean newTurn) {
        refillHand();
        for (CardInstance card : board) {
            card.reset(newTurn);
        }

        this.disabledTiming.clear();
    }

    /**
     * Draw cards if possible and necessary (hand size < MAX_HAND_SIZE and some cards are still in the draw pile)
     */
    public void refillHand() {
        while (hand.size() < 5 && !drawPile.isEmpty()) {
            hand.add(drawPile.removeFirst());
        }
    }

    /**
     * Checks whether player can block with a creature
     *
     * @param sneakyAttack is it a sneaky attack
     * @return true if he can block with a creature, false otherwise
     */
    public boolean canBlock(boolean sneakyAttack) {
        for (CardInstance card : board) {
            if (card.isAbleToBlock() && (!sneakyAttack || card.hasKeyword(CardKeyword.SNEAKY))) {
                return true;
            }
        }

        return false;
    }

    /**
     * @param sneakyAttack is it a sneaky attack
     * @return the list of cards that currently can block an attack
     */
    public List<CardInstance> getAvailableBlockers(boolean sneakyAttack) {
        return board.stream().filter(card -> card.isAbleToBlock()
                && (!sneakyAttack || card.hasKeyword(CardKeyword.SNEAKY))).toList();
    }

    @Override
    public String toString() {
        return "Player (name : " + name + ", team : " + team + ", mindbugs : " + mindBugs + ")";
    }

    /**
     * @return true if the player is a bot, false otherwise (default : false)
     */
    public boolean isAI() {
        return false;
    }
}
