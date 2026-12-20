export const Type = {
    RED: "RED",
    YELLOW: "YELLOW",
    GREEN: "GREEN",
    BLUE: "BLUE",
    WILD: "WILD",
} as const;

export type Type = (typeof Type)[keyof typeof Type];

export const Value = {
    ZERO: "0",
    ONE: "1",
    TWO: "2",
    THREE: "3",
    FOUR: "4",
    FIVE: "5",
    SIX: "6",
    SEVEN: "7",
    EIGHT: "8",
    NINE: "9",
    SKIP: "SKIP",
    REVERSE: "REVERSE",
    DRAW_TWO: "DRAW_TWO",
    DRAW_FOUR: "DRAW_FOUR",
    WILD: "WILD"
} as const;

export type Value = (typeof Value)[keyof typeof Value];