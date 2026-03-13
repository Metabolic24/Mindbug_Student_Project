// Get the image of the given card
export function getCardImage(cardId: number | undefined): string {
    const url = new URL("@/assets/cards/", import.meta.url)
    return cardId ? `${url}/${cardId}.jpg` : `${url}/back.png`
}

// Get the alternative description of the given card
export function getCardAlt(card: CommonCardInterface | undefined): string {
    return card?.id ? 'cards.' + card.id + '.name' : 'cards.back_placeholder';
}

// Retrieve the image corresponding to the given set
export function getSetImage(set: string) {
    const url = new URL("@/assets/sets/", import.meta.url)
    if (set) {
        return `${url}/${set}.png`
    } else {
        return `${url}/create_new_set.png`
    }
}
