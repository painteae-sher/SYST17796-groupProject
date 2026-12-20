import type { Card } from "../models/Card";
import type { Player } from "../models/Player";
import { Type, Value } from "../models/enums";


const BASE = "/api";

export interface ServerCard {
    color: string;
    symbol: string;
    wild?: boolean;
}

export interface ServerPlayer {
    name: string;
    username: string;
    handSize: number;
    ready: boolean;
    hand: ServerCard[];
}

export interface ServerGameState {
    game_active: boolean;
    turn: number;
    top_Card: ServerCard | null;
    active_player: string | null;
    player_count: number;
    winning_player: string | null;
    order: number;
    players: ServerPlayer[];
}

const symbolToValue: Record<string, Value> = {
    ZERO: Value.ZERO,
    ONE: Value.ONE,
    TWO: Value.TWO,
    THREE: Value.THREE,
    FOUR: Value.FOUR,
    FIVE: Value.FIVE,
    SIX: Value.SIX,
    SEVEN: Value.SEVEN,
    EIGHT: Value.EIGHT,
    NINE: Value.NINE,
    SKIP: Value.SKIP,
    REVERSE: Value.REVERSE,
    DRAW_TWO: Value.DRAW_TWO,
    WILD: Value.WILD,
    WILD_DRAW_FOUR: Value.DRAW_FOUR,
};

const valueToSymbol = Object.fromEntries(
    Object.entries(symbolToValue).map(([symbol, value]) => [value, symbol])
) as Record<Value, string>;
const digitNames = ["ZERO","ONE","TWO","THREE","FOUR","FIVE","SIX","SEVEN","EIGHT","NINE"];

function normalizeSymbol(s: string): string {
    const t = s.trim().toUpperCase().replace(/\s+/g, "_");
    return /^[0-9]$/.test(t) ? digitNames[Number(t)] : t;
}

export function toClientCard(c: ServerCard, id?: string): Card {
    return {
        id,
        cardType: c.color.toUpperCase() as Type, cardValue: symbolToValue[normalizeSymbol(c.symbol)],
    };
}

const symbolDisplay: Record<string, string> = {
    ZERO: "0", ONE: "1", TWO: "2", THREE: "3", FOUR: "4",
    FIVE: "5", SIX: "6", SEVEN: "7", EIGHT: "8", NINE: "9",
    SKIP: "Skip", REVERSE: "Reverse", DRAW_TWO: "Draw Two",
    WILD: "Wild", WILD_DRAW_FOUR: "Wild Draw Four",
};

function titleCase(s: string): string {
    return s.charAt(0).toUpperCase() + s.slice(1).toLowerCase();
}

// true = send "Red" / "Skip" style, false = send "RED" / "SKIP" style
const SEND_DISPLAY_TEXT = true;

export function toServerCard(card: Card): ServerCard {
    const name = valueToSymbol[card.cardValue]; // e.g. "DRAW_TWO"
    return SEND_DISPLAY_TEXT
        ? { color: titleCase(card.cardType), symbol: symbolDisplay[name] }
        : { color: card.cardType, symbol: name };
}


export function toClientPlayers(state: ServerGameState): Player[] {
    return state.players.map((p) => ({
        username: p.username,
        hand: [],
        handCount: p.handSize,
        isReady: p.ready,
    }));
}

export async function fetchState(): Promise<ServerGameState> {
    const response = await fetch(`${BASE}/state`);
    if (!response.ok) {
        throw new Error("Can't get the game state. Is the server running?");
    }
    return response.json();
}

export async function fetchPlayer(username: string): Promise<ServerPlayer | null> {
    const response = await fetch(`${BASE}/player/${encodeURIComponent(username)}`);
    if (!response.ok) {
        throw new Error("Can't get the player.");
    }
    const text = await response.text();
    return text ? JSON.parse(text) : null; // empty reply = player not found
}

async function sendAction(body: Record<string, unknown>): Promise<boolean> {
    const response = await fetch(`${BASE}/`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
    });
    if (!response.ok) {
        throw new Error("Can't send the action. Is the server running?");
    }
    return (await response.json()) === true;
}

export const joinLobby = (player: string) =>
    sendAction({ actionType: "ATTENDANCE", player, present: true });

export const leaveLobby = (player: string) =>
    sendAction({ actionType: "ATTENDANCE", player, present: false });

export const setReady = (player: string, ready: boolean) =>
    sendAction({ actionType: "READY", player, ready });

export const playCard = (player: string, card: Card, chosenColor?: Type) =>
    sendAction({ actionType: "PLAY", player, card: toServerCard(chosenColor? {...card, cardType:chosenColor}:card) });

export const drawCard = (player: string) =>
    sendAction({ actionType: "DRAW", player });

export const callUno = (player: string) =>
    sendAction({ actionType: "UNO", player });

export const callOut = (player: string) =>
    sendAction({ actionType: "CALLOUT", player });

export async function startGame(): Promise<boolean> {
    const response = await fetch(`${BASE}/start`, { method: "POST" });
    if (!response.ok) {
        throw new Error("Can't start the game.");
    }
    return (await response.json()) === true;
}