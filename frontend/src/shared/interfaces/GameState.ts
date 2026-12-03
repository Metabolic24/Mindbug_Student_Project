interface WsMessage {
    type: WsMessageType
    state: GameStateInterface
}

type WsMessageType =
    "STATE"
    | "CARD_PICKED"
    | "CARD_PLAYED"
    | "ATTACK_DECLARED"
    | "WAITING_ATTACK_RESOLUTION"
    | "CARD_DESTROYED"
    | "EFFECT_RESOLVED"
    | "CHOICE"
    | "NEW_TURN"
    | "LP_DOWN"
    | "FINISHED"
    | "REMATCH"
    | "WAITING_REMATCH";

interface GameStateInterface {
    uuid: string;
    offline: boolean
    duel: boolean;
    rematchCount: number;
    player: PlayerInterface
    ally?: PlayerInterface
    opponents: PlayerInterface[]
    currentPlayerID: string
    winners?: string[]
    choice?: ChoiceInterface | TargetChoiceInterface | SimultaneousEffectsChoiceInterface
    forcedAttack?: boolean
}