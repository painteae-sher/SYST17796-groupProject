import { useState } from "react";
import { ActiveGame } from "./components/ActiveGame";
import { Lobby } from "./components/Lobby";
import type { Card } from "./models/Card";
import { useGameSync } from "./api/useGameSync";
import {
    toClientPlayers,
    toClientCard,
    joinLobby,
    setReady,
    startGame,
    playCard,
    drawCard,
    callUno,
    callOut,
} from "./api/gameAPI";
import type { Type } from "./models/enums";
import {ColorChangeAnnouncement} from "./components/WildColorEffect.tsx";

export default function App() {
    const [currentUsername, setCurrentUsername] = useState<string | null>(null);
    const [statusMessage, setStatusMessage] = useState<string | null>(null);
    const { state, hand, refresh } = useGameSync(currentUsername);

    const [announcedColor, setAnnouncedColor] = useState<Type | null>(null);
    const players = state ? toClientPlayers(state) : [];
    const gameActive = state?.game_active ?? false;
    const activeTurnUsername = state?.active_player ?? "";
    const isClockwise = state?.order === 1;
    const topCard = state?.top_Card ? toClientCard(state.top_Card) : null;


    const send = async (action: () => Promise<boolean>, failMessage: string) => {
        let accepted = false;
        try {
            accepted = await action();
            setStatusMessage(accepted ? null : failMessage);
        } catch {
            setStatusMessage("Can't reach the server.");
        }
        await refresh();
        return accepted;
    };

    const handleJoinLobby = async (username: string) => {
        if (await send(() => joinLobby(username), "Couldn't join the lobby.")) {
            setCurrentUsername(username);
        }
    };

    const handleToggleReady = (username: string, isReady: boolean) =>
        send(() => setReady(username, isReady), "Couldn't change ready status.");

    const handleStartGame = () =>
        send(() => startGame(), "Couldn't start the game.");

    const handlePlayCard = (card: Card, _index?: number, chosenColor?:Type) => {
        if (!currentUsername) return;
        if (chosenColor)setAnnouncedColor(chosenColor);
        return send(() => playCard(currentUsername, card, chosenColor), "You can't play that card. and not allowed.  sorry :(");
    };

    const handleDrawCard = () => {
        if (!currentUsername) return;
        return send(() => drawCard(currentUsername), "Couldn't draw a card. shoose another one or else ");
    };

    if (!gameActive || !currentUsername || !topCard) {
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
            activeTurnUsername={activeTurnUsername}
            topCard={topCard}
            activeColor={topCard.cardType}
            isClockwise={isClockwise}
            hand={hand}
            statusMessage={statusMessage}
            onPlayCard={handlePlayCard}
            onDrawCard={handleDrawCard}
            onCallUno={() => send(() => callUno(currentUsername), "Couldn't call UNO.")}
            onCatchUno={() => send(() => callOut(currentUsername), "Nobody to catch.")}
        />
        <ColorChangeAnnouncement announcedColor={announcedColor} onComplete={()=>(setAnnouncedColor(null))}/></>
    );
}