import { Type, Value } from "./enums";

export interface Card {
    id?: string;
    cardValue: Value;
    cardType: Type;
}