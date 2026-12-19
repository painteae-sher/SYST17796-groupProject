import { useState } from "react";
import { motion } from "motion/react";
import { CheckCircle2, Circle, Play, Users } from "lucide-react";
import type { Player } from "../models/Player";

interface LobbyProps {
    players: Player[];
    currentUsername: string | null;
    statusMessage?:string|null;
    onJoinLobby: (username: string) => void;
    onToggleReady: (username: string, isReady: boolean) => void;
    onStartGame: () => void;
}

export function Lobby({
                          players,
                          currentUsername,
                          statusMessage,
                          onJoinLobby,
                          onToggleReady,
                          onStartGame,
                      }: LobbyProps) {
    const [nameInput, setNameInput] = useState("");

    const currentPlayer = players.find((p) => p.username === currentUsername);
    const allReady = players.length >= 2 && players.every((p) => p.isReady);

    const handleJoinSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        const trimmed = nameInput.trim();
        if (!trimmed) return;
        onJoinLobby(trimmed);
    };

    return (
        <div className="h-screen w-screen overflow-hidden bg-slate-900 flex items-center justify-center p-6 select-none">
            <motion.div
                initial={{ opacity: 0, y: 20, scale: 0.97 }}
                animate={{ opacity: 1, y: 0, scale: 1 }}
                className="w-full max-w-md bg-slate-800/90 border border-white/10 rounded-2xl shadow-2xl p-6 flex flex-col gap-6"
            >
                <div className="text-center">
                    <h1 className="text-3xl font-black tracking-tight text-white">
                        UNO <span className="text-blue-400">LOBBY</span>
                    </h1>
                    <p className="text-sm text-slate-400 mt-1">
                        {currentUsername
                            ? "Wait for all players to ready up"
                            : "Enter a username to join the table"}
                    </p>

                </div>
                {statusMessage && <p className="text-center text-sm text-red-400">{statusMessage}</p>}

                {!currentUsername ? (
                    <form onSubmit={handleJoinSubmit} className="flex flex-col gap-3">
                        <input
                            type="text"
                            value={nameInput}
                            onChange={(e) => setNameInput(e.target.value)}
                            placeholder="Your username..."
                            maxLength={16}
                            autoFocus
                            className="w-full px-4 py-3 rounded-xl bg-slate-900 border border-white/15 text-white placeholder-slate-500 focus:outline-none focus:border-blue-500"
                        />
                        <button
                            type="submit"
                            disabled={!nameInput.trim()}
                            className="w-full py-3 rounded-xl bg-blue-600 hover:bg-blue-500 disabled:opacity-40 disabled:cursor-not-allowed text-white font-bold cursor-pointer transition"
                        >
                            Join Lobby
                        </button>
                    </form>
                ) : (
                    <>
                        {/* Player Roster */}
                        <div className="flex flex-col gap-2">
                            <div className="flex items-center justify-between text-xs uppercase tracking-wider text-slate-400 px-1">
                <span className="flex items-center gap-1.5">
                  <Users className="w-3.5 h-3.5" />
                  Players ({players.length})
                </span>
                                <span>Status</span>
                            </div>

                            <div className="flex flex-col gap-2 max-h-56 overflow-y-auto">
                                {players.map((player) => (
                                    <div
                                        key={player.username}
                                        className={`flex items-center justify-between px-4 py-3 rounded-xl border ${
                                            player.username === currentUsername
                                                ? "bg-blue-500/15 border-blue-400/40"
                                                : "bg-slate-900/60 border-white/10"
                                        }`}
                                    >
                    <span className="text-white font-semibold">
                      {player.username}
                        {player.username === currentUsername && (
                            <span className="ml-2 text-xs text-blue-400">(You)</span>
                        )}
                    </span>

                                        <span
                                            className={`flex items-center gap-1.5 text-xs font-bold ${
                                                player.isReady ? "text-emerald-400" : "text-slate-400"
                                            }`}
                                        >
                      {player.isReady ? (
                          <>
                              <CheckCircle2 className="w-4 h-4" /> Ready
                          </>
                      ) : (
                          <>
                              <Circle className="w-4 h-4" /> Waiting
                          </>
                      )}
                    </span>
                                    </div>
                                ))}
                            </div>
                        </div>

                        {/* Ready Toggle & Start Button */}
                        <div className="flex flex-col gap-2.5">
                            {currentPlayer && (
                                <button
                                    type="button"
                                    onClick={() =>
                                        onToggleReady(currentPlayer.username, !currentPlayer.isReady)
                                    }
                                    className={`w-full py-3 rounded-xl font-bold cursor-pointer transition ${
                                        currentPlayer.isReady
                                            ? "bg-slate-700 hover:bg-slate-600 text-slate-200"
                                            : "bg-emerald-600 hover:bg-emerald-500 text-white"
                                    }`}
                                >
                                    {currentPlayer.isReady ? "Cancel Ready" : "Ready Up"}
                                </button>
                            )}

                            <button
                                type="button"
                                onClick={onStartGame}
                                disabled={!allReady}
                                className="w-full py-3 rounded-xl bg-blue-600 hover:bg-blue-500 disabled:opacity-40 disabled:cursor-not-allowed text-white font-bold flex items-center justify-center gap-2 cursor-pointer transition"
                            >
                                <Play className="w-4 h-4 fill-current" />
                                Start Game
                            </button>
                        </div>
                    </>
                )}
            </motion.div>
        </div>
    );
}