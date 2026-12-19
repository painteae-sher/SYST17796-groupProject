import { AnimatePresence, motion } from "motion/react";
import { FastForward, Layers, RefreshCw, StepForward } from "lucide-react";
import type { Card } from "../models/Card";
import type { Player } from "../models/Player";
import { Type } from "../models/enums";
import { UnoCard } from "./UnoCard";
import { PlayerView } from "./PlayerView";
import { TurnTracker } from "./TurnTracker";

const activeColorBadge: Record<Type, string> = {
    [Type.RED]: "bg-red-600",
    [Type.BLUE]: "bg-blue-600",
    [Type.GREEN]: "bg-emerald-600",
    [Type.YELLOW]: "bg-amber-400",
    [Type.WILD]: "bg-slate-600",
};

interface ActiveGameProps {
    players: Player[];
    currentUsername: string;
    activeTurnUsername: string;
    topCard: Card;
    activeColor: Type;
    isClockwise: boolean;
    hand: Card[];
    statusMessage: string | null;
    onPlayCard: (card: Card, index: number, chosenColor?: Type) => void;
    onDrawCard: () => void;
    onCallUno: () => void;
    onCatchUno: () => void;
    // Testing controls
    onNextTurn?: () => void;
    onReverse?: () => void;
    onSkip?: () => void;
}

export function ActiveGame({
                               players,
                               currentUsername,
                               activeTurnUsername,
                               topCard,
                               activeColor,
                               isClockwise,
                               hand,
                               statusMessage,
                               onPlayCard,
                               onDrawCard,
                               onCallUno,
                               onCatchUno,
                               onNextTurn,
                               onReverse,
                               onSkip,
                           }: ActiveGameProps) {
    const opponents = players.filter((p) => p.username !== currentUsername);
    const isMyTurn = activeTurnUsername === currentUsername;
    const canCatchUno = opponents.some((o) => o.handCount === 1);

    return (
        <div className="h-screen w-screen overflow-hidden bg-slate-900 grid grid-rows-[1fr_auto] select-none">
            {/* Main Table */}
            <main className="min-h-0 relative flex items-center justify-center">
                {/* Top-Left: Scrolling Turn Tracker */}
                <div className="absolute left-6 top-6 z-10">
                    <TurnTracker
                        players={players}
                        activeTurnUsername={activeTurnUsername}
                        currentUsername={currentUsername}
                        isClockwise={isClockwise}
                    />
                </div>

                {/* Top-Right: Testing Controls */}
                {(onNextTurn || onReverse || onSkip) && (
                    <div className="absolute right-6 top-6 z-10 flex items-center gap-2 bg-slate-800/80 border border-white/10 p-1.5 rounded-xl backdrop-blur-xs">
                        {onNextTurn && (
                            <button
                                type="button"
                                onClick={onNextTurn}
                                className="px-3 py-1.5 rounded-lg bg-slate-700 hover:bg-slate-600 text-white text-xs font-semibold flex items-center gap-1.5 cursor-pointer transition"
                            >
                                <StepForward className="w-3.5 h-3.5" />
                                End Turn
                            </button>
                        )}
                        {onReverse && (
                            <button
                                type="button"
                                onClick={onReverse}
                                className="px-3 py-1.5 rounded-lg bg-amber-500/20 hover:bg-amber-500/30 border border-amber-400/30 text-amber-300 text-xs font-semibold flex items-center gap-1.5 cursor-pointer transition"
                            >
                                <RefreshCw className="w-3.5 h-3.5" />
                                Reverse
                            </button>
                        )}
                        {onSkip && (
                            <button
                                type="button"
                                onClick={onSkip}
                                className="px-3 py-1.5 rounded-lg bg-purple-500/20 hover:bg-purple-500/30 border border-purple-400/30 text-purple-300 text-xs font-semibold flex items-center gap-1.5 cursor-pointer transition"
                            >
                                <FastForward className="w-3.5 h-3.5" />
                                Skip
                            </button>
                        )}
                    </div>
                )}

                {/* Status Toast */}
                {statusMessage && (
                    <div className="absolute top-6 px-4 py-1.5 rounded-full bg-slate-800/90 border border-white/10 text-xs font-semibold text-slate-200">
                        {statusMessage}
                    </div>
                )}

                {/* Center Draw Deck & Discard Pile */}
                <div className="flex items-center gap-10">
                    <motion.button
                        type="button"
                        whileHover={isMyTurn ? { scale: 1.05, y: -4 } : undefined}
                        whileTap={isMyTurn ? { scale: 0.96 } : undefined}
                        onClick={onDrawCard}
                        disabled={!isMyTurn}
                        className={`w-24 aspect-[2/3] rounded-xl bg-gradient-to-br from-slate-700 to-slate-900 border-2 border-white/25 shadow-xl flex flex-col items-center justify-center gap-2 text-white ${
                            isMyTurn
                                ? "cursor-pointer hover:border-blue-400"
                                : "opacity-50 cursor-not-allowed"
                        }`}
                    >
                        <Layers className="w-6 h-6 text-blue-400" />
                        <span className="text-xs font-bold tracking-wider uppercase">
              Draw
            </span>
                    </motion.button>

                    <div className="flex flex-col items-center gap-2">
                        <div className="relative w-24 aspect-[2/3]">
                            <AnimatePresence mode="popLayout">
                                <motion.div
                                    key={topCard.id ?? `${topCard.cardType}-${topCard.cardValue}`}
                                    initial={{ opacity: 0, scale: 1.2, y: 30, rotate: -8 }}
                                    animate={{ opacity: 1, scale: 1, y: 0, rotate: 0 }}
                                    exit={{ opacity: 0, scale: 0.9 }}
                                    transition={{ type: "spring", stiffness: 320, damping: 24 }}
                                    className="absolute inset-0"
                                >
                                    <UnoCard card={topCard} size="lg" disabled />
                                </motion.div>
                            </AnimatePresence>
                        </div>

                        <div className="flex items-center gap-1.5 text-xs text-slate-400">
              <span
                  className={`w-2.5 h-2.5 rounded-full ${activeColorBadge[activeColor]}`}
              />
                            <span className="uppercase tracking-wider font-semibold">
                {activeColor}
              </span>
                        </div>
                    </div>
                </div>
            </main>

            {/* Bottom: PlayerView */}
            <footer className="w-full">
                <PlayerView
                    hand={hand}
                    isMyTurn={isMyTurn}
                    canCatchUno={canCatchUno}
                    onPlayCard={onPlayCard}
                    onCallUno={onCallUno}
                    onCatchUno={onCatchUno}
                />
            </footer>
        </div>
    );
}