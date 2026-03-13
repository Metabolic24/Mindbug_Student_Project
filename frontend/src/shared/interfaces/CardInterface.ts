interface CommonCardInterface {
    id: number
    power: number
    keywords?: string[]
}

interface LightCardInterface extends CommonCardInterface {
    evolutionId?: number
    parentId?: number
    setName: string
}

interface CardInterface extends CommonCardInterface {
    uuid: string
    ownerId: string
    hidden: boolean

    basePower: number
    keywords: string[]

    stillTough: boolean
    ableToBlock: boolean
    ableToAttack: boolean
    ableToAttackTwice: boolean
    hasAction: boolean
}

type CardLocation = "Hand" | "Board"

interface SelectedCardInterface extends CardInterface {
    location: CardLocation
}
