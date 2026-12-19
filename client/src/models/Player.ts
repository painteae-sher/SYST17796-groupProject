import { Card } from "./Card";

export interface Player {
    username: string;
    hand: Card[];
    handCount: number;
    isReady: boolean;
}