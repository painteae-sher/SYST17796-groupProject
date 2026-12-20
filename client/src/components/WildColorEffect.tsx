import { useEffect, useRef } from "react";
import {
    AnimatePresence,
    animate,
    motion,
    useMotionValue,
    useVelocity,
} from "motion/react";
import { Type } from "../models/enums";

type WildChoice = Type.RED | Type.YELLOW | Type.GREEN | Type.BLUE;

interface ColorOption {
    type: WildChoice;
    label: string;
    tileClass: string;
    textClass: string;
    glowBg: string;
}
//test

const COLOR_OPTIONS: ColorOption[] = [
    {
        type: Type.RED,
        label: "RED",
        tileClass: "bg-red-600 border-red-300/60 text-white shadow-red-600/40",
        textClass: "text-red-400",
        glowBg: "radial-gradient(circle at center, rgba(220,38,38,0.85) 0%, rgba(127,29,29,0.55) 55%, rgba(15,23,42,0.92) 100%)",
    },
    {
        type: Type.YELLOW,
        label: "YELLOW",
        tileClass: "bg-amber-400 border-amber-100/70 text-slate-950 shadow-amber-400/40",
        textClass: "text-amber-300",
        glowBg: "radial-gradient(circle at center, rgba(251,191,36,0.85) 0%, rgba(180,83,9,0.55) 55%, rgba(15,23,42,0.92) 100%)",
    },
    {
        type: Type.GREEN,
        label: "GREEN",
        tileClass: "bg-emerald-600 border-emerald-300/60 text-white shadow-emerald-600/40",
        textClass: "text-emerald-400",
        glowBg: "radial-gradient(circle at center, rgba(5,150,105,0.85) 0%, rgba(6,78,59,0.55) 55%, rgba(15,23,42,0.92) 100%)",
    },
    {
        type: Type.BLUE,
        label: "BLUE",
        tileClass: "bg-blue-600 border-blue-300/60 text-white shadow-blue-600/40",
        textClass: "text-blue-400",
        glowBg: "radial-gradient(circle at center, rgba(37,99,235,0.85) 0%, rgba(30,58,138,0.55) 55%, rgba(15,23,42,0.92) 100%)",
    },
];

/* -------------------------------------------------------------------------- */
/*  1. Bobble-Hover 2x2 Color Picker (ONLY for the player who played WILD)    */
/* -------------------------------------------------------------------------- */

interface BobbleTileProps {
    option: ColorOption;
    pointerVX: ReturnType<typeof useVelocity>;
    pointerVY: ReturnType<typeof useVelocity>;
    onSelect: (color: WildChoice) => void;
}

function BobbleTile({ option, pointerVX, pointerVY, onSelect }: BobbleTileProps) {
    const x = useMotionValue(0);
    const y = useMotionValue(0);
    const rotate = useMotionValue(0);
    const scale = useMotionValue(1);

    const triggerBobble = () => {
        // Clamp pointer velocity so fast flicks feel punchy without flying off-screen
        const vx = Math.max(-900, Math.min(900, pointerVX.get()));
        const vy = Math.max(-900, Math.min(900, pointerVY.get()));
        const speed = Math.min(1, Math.hypot(vx, vy) / 900);

        const spring = { type: "spring" as const, stiffness: 280, damping: 12, mass: 0.7 };

        animate(x, 0, { ...spring, velocity: vx * 0.25 });
        animate(y, 0, { ...spring, velocity: vy * 0.25 });
        animate(rotate, 0, { ...spring, velocity: (vx * 0.08) || (speed > 0.1 ? 18 : 8) });
        animate(scale, [1, 1.08 + speed * 0.08, 1.04], {
            duration: 0.35,
            ease: "easeOut",
        });
    };

    const resetScale = () => {
        animate(scale, 1, { type: "spring", stiffness: 320, damping: 20 });
    };

    return (
        <motion.button
            type="button"
            onHoverStart={triggerBobble}
            onHoverEnd={resetScale}
            whileTap={{ scale: 0.94 }}
            onClick={() => onSelect(option.type)}
            style={{ x, y, rotate, scale }}
            className={`h-28 w-36 rounded-2xl border-2 font-black text-xl tracking-wider shadow-xl cursor-pointer flex items-center justify-center select-none ${option.tileClass}`}
        >
            {option.label}
        </motion.button>
    );
}

interface WildColorPickerProps {
    isOpen: boolean;
    onSelect: (color: WildChoice) => void;
    onCancel?: () => void;
}

export function WildColorPicker({ isOpen, onSelect, onCancel }: WildColorPickerProps) {
    const pointerX = useMotionValue(0);
    const pointerY = useMotionValue(0);
    const pointerVX = useVelocity(pointerX);
    const pointerVY = useVelocity(pointerY);

    useEffect(() => {
        if (!isOpen) return;
        const handleMove = (e: PointerEvent) => {
            pointerX.set(e.clientX);
            pointerY.set(e.clientY);
        };
        window.addEventListener("pointermove", handleMove);
        return () => window.removeEventListener("pointermove", handleMove);
    }, [isOpen, pointerX, pointerY]);

    return (
        <AnimatePresence>
            {isOpen && (
                <motion.div
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    exit={{ opacity: 0 }}
                    className="fixed inset-0 z-50 bg-slate-950/75 backdrop-blur-sm flex items-center justify-center p-4"
                >
                    <motion.div
                        initial={{ opacity: 0, scale: 0.88, y: 20 }}
                        animate={{ opacity: 1, scale: 1, y: 0 }}
                        exit={{ opacity: 0, scale: 0.9, y: 16 }}
                        transition={{ type: "spring", stiffness: 320, damping: 24 }}
                        className="bg-slate-900/95 border border-white/15 rounded-3xl p-7 shadow-2xl flex flex-col items-center gap-6"
                    >
                        <h2 className="text-white text-xl font-black tracking-wide uppercase">
                            Choose a Colour
                        </h2>

                        {/* 2x2 Bobble-Hover Grid */}
                        <div className="grid grid-cols-2 gap-4">
                            {COLOR_OPTIONS.map((opt) => (
                                <BobbleTile
                                    key={opt.type}
                                    option={opt}
                                    pointerVX={pointerVX}
                                    pointerVY={pointerVY}
                                    onSelect={onSelect}
                                />
                            ))}
                        </div>

                        {onCancel && (
                            <button
                                type="button"
                                onClick={onCancel}
                                className="text-xs font-semibold text-slate-400 hover:text-white cursor-pointer transition"
                            >
                                Cancel
                            </button>
                        )}
                    </motion.div>
                </motion.div>
            )}
        </AnimatePresence>
    );
}

/* -------------------------------------------------------------------------- */
/*  2. Zoom-Hero Background & Foreground Announcement (Top of ALL UI)         */
/* -------------------------------------------------------------------------- */

interface ColorChangeAnnouncementProps {
    announcedColor: Type | null;
    onComplete: () => void;
}

export function ColorChangeAnnouncement({
                                            announcedColor,
                                            onComplete,
                                        }: ColorChangeAnnouncementProps) {
    const option = COLOR_OPTIONS.find((c) => c.type === announcedColor);
    const onCompleteRef = useRef(onComplete);
    onCompleteRef.current = onComplete;

    useEffect(() => {
        if (!announcedColor) return;
        const timer = setTimeout(() => onCompleteRef.current(), 1800);
        return () => clearTimeout(timer);
    }, [announcedColor]);

    return (
        <AnimatePresence>
            {option && (
                <motion.div
                    key={option.type}
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    exit={{ opacity: 0 }}
                    transition={{ duration: 0.25 }}
                    className="fixed inset-0 z-[60] pointer-events-none flex items-center justify-center overflow-hidden"
                >
                    {/* Zoom-Hero Background Wash: scales up, blurs, and fades */}
                    <motion.div
                        initial={{ scale: 0.85, opacity: 0.95, filter: "blur(0px)" }}
                        animate={{ scale: 1.45, opacity: 0.35, filter: "blur(18px)" }}
                        exit={{ scale: 1.65, opacity: 0, filter: "blur(28px)" }}
                        transition={{ duration: 1.7, ease: [0.16, 1, 0.3, 1] }}
                        style={{ background: option.glowBg }}
                        className="absolute inset-0"
                    />

                    {/* Foreground Announcement Text */}
                    <motion.div
                        initial={{ opacity: 0, scale: 0.8, y: 24 }}
                        animate={{ opacity: 1, scale: 1, y: 0 }}
                        exit={{ opacity: 0, scale: 1.12, y: -16 }}
                        transition={{ type: "spring", stiffness: 280, damping: 22 }}
                        className="relative z-10 flex flex-col items-center text-center drop-shadow-[0_6px_24px_rgba(0,0,0,0.85)]"
                    >
            <span className="text-white/90 text-xl sm:text-2xl font-bold tracking-widest uppercase">
              Colour Changed to...
            </span>
                        <motion.span
                            initial={{ opacity: 0, scale: 0.65, y: 12 }}
                            animate={{ opacity: 1, scale: 1, y: 0 }}
                            transition={{ delay: 0.22, type: "spring", stiffness: 320, damping: 18 }}
                            className={`mt-2 text-6xl sm:text-7xl font-black tracking-tight ${option.textClass}`}
                        >
                            {option.label}
                        </motion.span>
                    </motion.div>
                </motion.div>
            )}
        </AnimatePresence>
    );
}