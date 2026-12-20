import { motion } from "motion/react";
import type { Card } from "../models/Card";
import { Type, Value } from "../models/enums";

const colorNameMap: Record<Type, string> = {
    [Type.RED]: "Red",
    [Type.YELLOW]: "Yellow",
    [Type.GREEN]: "Green",
    [Type.BLUE]: "Blue",
    [Type.WILD]: "Wild",
};

const valueNameMap: Record<Value, string> = {
    [Value.ZERO]: "Zero",
    [Value.ONE]: "One",
    [Value.TWO]: "Two",
    [Value.THREE]: "Three",
    [Value.FOUR]: "Four",
    [Value.FIVE]: "Five",
    [Value.SIX]: "Six",
    [Value.SEVEN]: "Seven",
    [Value.EIGHT]: "Eight",
    [Value.NINE]: "Nine",
    [Value.SKIP]: "Skip",
    [Value.REVERSE]: "Reverse",
    [Value.DRAW_TWO]: "Draw Two",
    [Value.DRAW_FOUR]: "Draw Four",
    [Value.WILD]: "Wild",
};

function getCardImagePath(card: Card): string {
    const color = colorNameMap[card.cardType];
    const value = valueNameMap[card.cardValue];

    // Adjust this if your Wild filenames differ (e.g., "Wild.jpg" or "Wild Draw Four.jpg")
    if (card.cardType === Type.WILD) {
        return card.cardValue === Value.DRAW_FOUR
            ? "/cards/Wild Draw Four.jpg"
            : "/cards/Wild.jpg";
    }

    return `/cards/${color} ${value}.jpg`;
}

interface UnoCardProps {
    card: Card;
    onClick?: () => void;
    disabled?: boolean;
    size?: "sm" | "md" | "lg";
}

export function UnoCard({
                            card,
                            onClick,
                            disabled = false,
                            size = "md",
                        }: UnoCardProps) {
    const sizeClasses = {
        sm: "w-14 rounded-md",
        md: "w-20 rounded-lg",
        lg: "w-24 rounded-xl",
    }[size];

    const imagePath = getCardImagePath(card);

    return (
        <motion.button
            type="button"
            layout
            whileHover={disabled ? undefined : { y: -16, scale: 1.06, zIndex: 20 }}
            whileTap={disabled ? undefined : { scale: 0.96 }}
            transition={{ type: "spring", stiffness: 350, damping: 22 }}
            onClick={onClick}
            disabled={disabled}
            className={`relative ${sizeClasses} aspect-[2/3] bg-white shadow-lg overflow-hidden select-none border border-black/20 ${
                disabled ? "opacity-60 cursor-not-allowed" : "cursor-pointer"
            }`}
        >
            <img
                src={imagePath}
                alt={`${card.cardType} ${card.cardValue}`}
                draggable={false}
                className="w-full h-full object-cover"
            />
        </motion.button>
    );
}