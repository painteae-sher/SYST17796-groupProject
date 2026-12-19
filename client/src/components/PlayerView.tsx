import { useState } from "react";
import { AnimatePresence, motion } from "motion/react";
import { AlertTriangle, Megaphone } from "lucide-react";
import type { Card } from "../models/Card";
import { Type } from "../models/enums";
import { HandCarousel } from "./HandCarousel";

const WILD_COLORS: { type: Type; label: string; bg: string }[] = [
    { type: Type.RED, label: "Red", bg: "bg-red-600 hover:bg-red-500" },
    { type: Type.BLUE, label: "Blue", bg: "bg-blue-600 hover:bg-blue-500" },
    { type: Type.GREEN, label: "Green", bg: "bg-emerald-600 hover:bg-emerald-500" },
    { type: Type.YELLOW, label: "Yellow", bg: "bg-amber-400 hover:bg-amber-300 text-slate-900" },
];

interface PlayerViewProps {
    hand: Card[];
    isMyTurn: boolean;
    canCatchUno: boolean;
    onPlayCard: (card: Card, index: number, chosenColor?: Type) => void;
    onCallUno: () => void;
    onCatchUno: () => void;
}

export function PlayerView({
                               hand,
                               isMyTurn,
                               canCatchUno,
                               onPlayCard,
                               onCallUno,
                               onCatchUno,
                           }: PlayerViewProps) {
    const [pendingWild, setPendingWild] = useState<{ card: Card; index: number } | null>(null);

    const handleCardClick = (card: Card, index: number) => {
        if (!isMyTurn) return;

        if (card.cardType === Type.WILD) {
            setPendingWild({ card, index });
            return;
        }

        onPlayCard(card, index);
    };

    const handlePickColor = (color: Type) => {
        if (!pendingWild) return;
        onPlayCard(pendingWild.card, pendingWild.index, color);
        setPendingWild(null);
    };

    const canCallUno = hand.length <= 2 && hand.length > 0;

    return (
        <div className="relative w-full flex flex-col items-center">
            {/* Action Bar */}
            <div className="flex items-center gap-3 mb-1">
        <span
            className={`px-3 py-1 rounded-full text-xs font-bold tracking-wide ${
                isMyTurn
                    ? "bg-emerald-500/20 text-emerald-300 border border-emerald-400/40"
                    : "bg-slate-800 text-slate-400 border border-white/10"
            }`}
        >
          {isMyTurn ? "Your Turn" : "Waiting for Opponent..."}
        </span>

                {canCallUno && (
                    <motion.button
                        whileHover={{ scale: 1.05 }}
                        whileTap={{ scale: 0.95 }}
                        onClick={onCallUno}
                        className="px-4 py-1.5 rounded-full bg-red-600 hover:bg-red-500 text-white text-xs font-black tracking-wider flex items-center gap-1.5 shadow-lg cursor-pointer"
                    >
                        <Megaphone className="w-3.5 h-3.5" />
                        UNO!
                    </motion.button>
                )}

                {canCatchUno && (
                    <motion.button
                        whileHover={{ scale: 1.05 }}
                        whileTap={{ scale: 0.95 }}
                        onClick={onCatchUno}
                        className="px-4 py-1.5 rounded-full bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-black tracking-wider flex items-center gap-1.5 shadow-lg cursor-pointer"
                    >
                        <AlertTriangle className="w-3.5 h-3.5" />
                        CATCH UNO
                    </motion.button>
                )}
            </div>

            {/* Fanned Hand */}
            <HandCarousel
                cards={hand}
                onPlayCard={handleCardClick}
                disabled={!isMyTurn}
            />

            {/* Wild Color Picker Modal */}
            <AnimatePresence>
                {pendingWild && (
                    <motion.div
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        exit={{ opacity: 0 }}
                        className="fixed inset-0 z-50 bg-black/70 backdrop-blur-xs flex items-center justify-center p-4"
                    >
                        <motion.div
                            initial={{ scale: 0.9, y: 16 }}
                            animate={{ scale: 1, y: 0 }}
                            exit={{ scale: 0.9, y: 16 }}
                            className="bg-slate-800 border border-white/15 rounded-2xl p-6 w-full max-w-xs shadow-2xl flex flex-col gap-4"
                        >
                            <h2 className="text-white text-lg font-bold text-center">
                                Choose Wild Color
                            </h2>

                            <div className="grid grid-cols-2 gap-3">
                                {WILD_COLORS.map((c) => (
                                    <button
                                        key={c.type}
                                        type="button"
                                        onClick={() => handlePickColor(c.type)}
                                        className={`py-3 rounded-xl font-bold text-white cursor-pointer transition ${c.bg}`}
                                    >
                                        {c.label}
                                    </button>
                                ))}
                            </div>

                            <button
                                type="button"
                                onClick={() => setPendingWild(null)}
                                className="text-xs text-slate-400 hover:text-white cursor-pointer"
                            >
                                Cancel
                            </button>
                        </motion.div>
                    </motion.div>
                )}
            </AnimatePresence>
        </div>
    );
}