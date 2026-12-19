import { useState } from "react";
import { ActiveGame } from "./components/ActiveGame";
import { Lobby } from "./components/Lobby";
import type { Card } from "./models/Card";
import type { Player } from "./models/Player";
import { Type, Value } from "./models/enums";
import { ColorChangeAnnouncement } from "./components/WildColorEffect.tsx";

const cardPool: Card[] = [
    { cardType: Type.BLUE, cardValue: Value.ONE },
    { cardType: Type.BLUE, cardValue: Value.THREE },
    { cardType: Type.BLUE, cardValue: Value.FIVE },
    { cardType: Type.BLUE, cardValue: Value.SEVEN },
    { cardType: Type.BLUE, cardValue: Value.SKIP },
    { cardType: Type.BLUE, cardValue: Value.REVERSE },
    { cardType: Type.BLUE, cardValue: Value.DRAW_TWO },
    { cardType: Type.RED, cardValue: Value.FOUR },
    { cardType: Type.GREEN, cardValue: Value.SIX },
    { cardType: Type.WILD, cardValue: Value.WILD },
];

const initialHand: Card[] = cardPool.slice(0, 7).map((c, i) => ({
    ...c,
    id: `init-${i}`,
}));

export default function App() {
    const [announcedColor, setAnnouncedColor] = useState<Type | null>(null);
    const [gameActive, setGameActive] = useState(false);
    const [currentUsername, setCurrentUsername] = useState<string | null>(null);
    const [players, setPlayers] = useState<Player[]>([
        { username: "Bot_Alice", hand: [], handCount: 7, isReady: true },
        { username: "Bot_Bob", hand: [], handCount: 5, isReady: true },
        { username: "Bot_Charlie", hand: [], handCount: 3, isReady: true },
    ]);

    const [hand, setHand] = useState<Card[]>(initialHand);
    const [topCard, setTopCard] = useState<Card>({ ...cardPool[0], id: "start" });
    const [activeColor, setActiveColor] = useState<Type>(Type.BLUE);
    const [isClockwise, setIsClockwise] = useState(true);
    const [turnIndex, setTurnIndex] = useState(0);
    const [statusMessage, setStatusMessage] = useState<string | null>(null);

    const stepTurn = (steps: number, clockwise = isClockwise) => {
        const delta = clockwise ? steps : -steps;
        setTurnIndex((prev) => ((prev + delta) % players.length + players.length) % players.length);
    };

    const handleJoinLobby = (username: string) => {
        setCurrentUsername(username);
        setPlayers((prev) => [
            ...prev,
            { username, hand: [], handCount: initialHand.length, isReady: false },
        ]);
    };

    const handleToggleReady = (username: string, isReady: boolean) => {
        setPlayers((prev) =>
            prev.map((p) => (p.username === username ? { ...p, isReady } : p))
        );
    };

    const handleStartGame = () => {
        // Start on your turn
        const myIdx = players.findIndex((p) => p.username === currentUsername);
        setTurnIndex(myIdx >= 0 ? myIdx : 0);
        setGameActive(true);
        setStatusMessage("Game started! Your turn.");
    };

    const handlePlayCard = (card: Card, index: number, chosenColor?: Type) => {
        setTopCard({ ...card, id: crypto.randomUUID() });
        setActiveColor(chosenColor ?? card.cardType);

        if (chosenColor) {
            setAnnouncedColor(chosenColor);
        }

        let nextClockwise = isClockwise;
        if (card.cardValue === Value.REVERSE) {
            nextClockwise = !isClockwise;
            setIsClockwise(nextClockwise);
        }

        setHand((prev) => prev.filter((_, i) => i !== index));
        setStatusMessage(
            chosenColor
                ? `Played WILD — Colour changed to ${chosenColor}`
                : `Played ${card.cardType} ${card.cardValue}`
        );
        stepTurn(card.cardValue === Value.SKIP ? 2 : 1, nextClockwise);
    };

    const handleDrawCard = () => {
        const randomCard = cardPool[Math.floor(Math.random() * cardPool.length)];
        setHand((prev) => [...prev, { ...randomCard, id: crypto.randomUUID() }]);
        setStatusMessage("Drew a card.");
    };

    const handleNextTurn = () => {
        stepTurn(1);
        setStatusMessage("Turn ended.");
    };

    const handleReverse = () => {
        const nextClockwise = !isClockwise;
        setIsClockwise(nextClockwise);
        setStatusMessage(
            `Direction reversed (${nextClockwise ? "Clockwise" : "Counter-Clockwise"})`
        );
    };

    const handleSkip = () => {
        stepTurn(2);
        setStatusMessage("Skipped next player!");
    };

    if (!gameActive || !currentUsername) {
        return (
            <Lobby
                players={players}
                currentUsername={currentUsername}
                onJoinLobby={handleJoinLobby}
                onToggleReady={handleToggleReady}
                onStartGame={handleStartGame}
            />
        );
    }

    return (
        <>
        <ActiveGame
            players={players}
            currentUsername={currentUsername}
            activeTurnUsername={players[turnIndex]?.username ?? ""}
            topCard={topCard}
            activeColor={activeColor}
            isClockwise={isClockwise}
            hand={hand}
            statusMessage={statusMessage}
            onPlayCard={handlePlayCard}
            onDrawCard={handleDrawCard}
            onCallUno={() => setStatusMessage(`${currentUsername} shouted UNO!`)}
            onCatchUno={() => setStatusMessage("Caught an opponent without UNO!")}
            onNextTurn={handleNextTurn}
            onReverse={handleReverse}
            onSkip={handleSkip}
        />
    <ColorChangeAnnouncement
        announcedColor={announcedColor}
        onComplete={() => setAnnouncedColor(null)}
    />
    </>
    );
}