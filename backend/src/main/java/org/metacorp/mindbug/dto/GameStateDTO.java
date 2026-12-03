package org.metacorp.mindbug.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.metacorp.mindbug.dto.choice.AbstractChoiceDTO;

import java.util.Set;
import java.util.UUID;

/**
 * DTO for game state data
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"uuid", "offline", "players", "currentPlayerID", "winners", "card", "choice", "forcedAttack"})
public class GameStateDTO {
    @NonNull
    private UUID uuid;
    @NonNull
    private Set<PlayerDTO> players;
    @NonNull
    private UUID currentPlayerID;
    @NonNull
    private Boolean offline;

    private Set<UUID> winners;

    private AbstractChoiceDTO choice; // This field may be null

    private boolean forcedAttack;

    public PlayerDTO getPlayerById(UUID playerId) {
        return players.stream().filter(playerDTO -> playerDTO.getUuid().equals(playerId)).findFirst().orElse(null);
    }
}
