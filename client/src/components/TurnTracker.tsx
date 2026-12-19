import { motion } from "motion/react";
import { ArrowDown } from "lucide-react";
import type { Player } from "../models/Player";

interface TurnTrackerProps {
    players: Player[];
    activeTurnUsername: string;
    currentUsername: string;
    isClockwise: boolean;
}

const ITEM_HEIGHT = 56;

export function TurnTracker({
                                players,
                                activeTurnUsername,
                                currentUsername,
                                isClockwise,
                            }: TurnTrackerProps) {
    const activeIndex = Math.max(
        0,
        players.findIndex((p) => p.username === activeTurnUsername)
    );
    const count = players.length;

    return (
        <aside className="flex items-center gap-3 select-none">
            {/* Direction Arrow Rail */}
            <div className="flex flex-col items-center gap-1.5">
                <motion.div
                    animate={{ rotate: isClockwise ? 0 : 180 }}
                    transition={{ type: "spring", stiffness: 320, damping: 22 }}
                    className={`w-7 h-7 rounded-full border flex items-center justify-center shadow-md ${
                        isClockwise
                            ? "bg-blue-500/20 border-blue-400/50 text-blue-300"
                            : "bg-amber-500/20 border-amber-400/50 text-amber-300"
                    }`}
                    title={isClockwise ? "Clockwise" : "Counter-Clockwise"}
                >
                    <ArrowDown className="w-4 h-4" />
                </motion.div>
            </div>

            {/* Vertical Scroll-Highlight List */}
            <div
                className="relative w-52 overflow-hidden flex items-center"
                style={{ height: ITEM_HEIGHT * 3 }}
            >
                {/* Subtle center highlight bar */}
                <div
                    className="pointer-events-none absolute inset-x-0 top-1/2 -translate-y-1/2 rounded-xl bg-white/5 border-l-2 border-blue-400"
                    style={{ height: ITEM_HEIGHT - 8 }}
                />

                {players.map((player, index) => {
                    // Shortest circular offset so the active player stays centered at 0
                    let offset = index - activeIndex;
                    if (count > 2) {
                        const half = Math.floor(count / 2);
                        offset = ((offset + count + half) % count) - half;
                    }

                    const isActive = offset === 0;
                    const isYou = player.username === currentUsername;
                    const distance = Math.abs(offset);

                    return (
                        <motion.div
                            key={player.username}
                            initial={false}
                            animate={{
                                y: offset * ITEM_HEIGHT,
                                scale: isActive ? 1 : 0.86,
                                opacity: isActive ? 1 : distance === 1 ? 0.45 : 0.15,
                                filter: isActive ? "blur(0px)" : `blur(${distance * 1.5}px)`,
                            }}
                            transition={{
                                type: "spring",
                                stiffness: 300,
                                damping: 26,
                            }}
                            className="absolute left-0 right-0 px-3 flex items-center justify-between origin-left"
                            style={{
                                top: "50%",
                                marginTop: -(ITEM_HEIGHT / 2),
                                height: ITEM_HEIGHT,
                            }}
                        >
                            <div className="flex items-center gap-2 min-w-0">
                <span
                    className={`truncate font-extrabold tracking-tight ${
                        isActive ? "text-lg text-white" : "text-base text-slate-300"
                    }`}
                >
                  {player.username}
                </span>
                                {isYou && (
                                    <span className="text-[10px] uppercase tracking-wider px-1.5 py-0.5 rounded bg-blue-500/25 text-blue-300 font-bold">
                    You
                  </span>
                                )}
                            </div>

                            {/* Mini Card Silhouette Counter */}
                            <div
                                className={`relative w-7 h-10 rounded-[5px] border-2 flex items-center justify-center shrink-0 shadow-sm transition-colors ${
                                    player.handCount === 1
                                        ? "bg-red-600 border-red-300 text-white shadow-red-500/40 animate-pulse"
                                        : player.handCount === 2
                                            ? "bg-amber-400 border-amber-200 text-slate-950 shadow-amber-400/30"
                                            : "bg-slate-800 border-slate-500/70 text-slate-100"
                                }`}
                                title={`${player.handCount} ${player.handCount === 1 ? "card" : "cards"} left`}
                            >
                                <div className="pointer-events-none absolute inset-[3px] rounded-[2px] border border-current/25" />
                                <span className="relative text-xs font-black font-mono leading-none">
                  {player.handCount}
                </span>
                            </div>
                        </motion.div>
                    );
                })}
            </div>
        </aside>
    );
}