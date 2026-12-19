import { AnimatePresence, motion } from "motion/react";
import type { Card } from "../models/Card";
import { UnoCard } from "./UnoCard";

interface HandCarouselProps {
    cards: Card[];
    onPlayCard: (card: Card, index: number) => void;
    disabled?: boolean;
}

export function HandCarousel({
                                 cards,
                                 onPlayCard,
                                 disabled = false,
                             }: HandCarouselProps) {
    const middleIndex = (cards.length - 1) / 2;

    // Dynamically tighten overlap so large hands stay inside the fixed window
    const overlapClass =
        cards.length > 14
            ? "-ml-12"
            : cards.length > 10
                ? "-ml-9"
                : cards.length > 7
                    ? "-ml-7"
                    : "-ml-5";

    return (
        <div className="w-full h-40 px-4 pb-4 flex items-end justify-center overflow-visible">
            <div className="flex items-end justify-center max-w-full">
                <AnimatePresence mode="popLayout">
                    {cards.map((card, index) => {
                        const offset = index - middleIndex;
                        const rotateDeg = Math.max(-14, Math.min(14, offset * 2.2));
                        const dropY = Math.abs(offset) * 2.5;

                        return (
                            <motion.div
                                key={card.id ?? `${card.cardType}-${card.cardValue}-${index}`}
                                layout
                                initial={{ opacity: 0, y: 50, scale: 0.75, rotate: 8 }}
                                animate={{ opacity: 1, y: dropY, scale: 1, rotate: rotateDeg }}
                                exit={{ opacity: 0, y: -110, scale: 0.85, rotate: 0 }}
                                whileHover={
                                    disabled
                                        ? undefined
                                        : { y: -24, scale: 1.15, rotate: 0, zIndex: 40 }
                                }
                                transition={{
                                    type: "spring",
                                    stiffness: 360,
                                    damping: 26,
                                    mass: 0.8,
                                }}
                                style={{ zIndex: index }}
                                className={`relative shrink-0 ${index === 0 ? "" : overlapClass}`}
                            >
                                <UnoCard
                                    card={card}
                                    size="md"
                                    disabled={disabled}
                                    onClick={() => onPlayCard(card, index)}
                                />
                            </motion.div>
                        );
                    })}
                </AnimatePresence>
            </div>
        </div>
    );
}