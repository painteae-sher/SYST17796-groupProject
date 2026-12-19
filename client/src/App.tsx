import { useState } from "react";
import { HandCarousel } from "./components/HandCarousel";
import { UnoCard } from "./components/UnoCard";
import type { Card } from "./models/Card";
import { Type, Value } from "./models/enums";

const bluePool: Card[] = [
    { cardType: Type.BLUE, cardValue: Value.ONE },
    { cardType: Type.BLUE, cardValue: Value.THREE },
    { cardType: Type.BLUE, cardValue: Value.FIVE },
    { cardType: Type.BLUE, cardValue: Value.SIX },
    { cardType: Type.BLUE, cardValue: Value.SEVEN },
    { cardType: Type.BLUE, cardValue: Value.EIGHT },
    { cardType: Type.BLUE, cardValue: Value.NINE },
    { cardType: Type.BLUE, cardValue: Value.SKIP },
    { cardType: Type.BLUE, cardValue: Value.REVERSE },
    { cardType: Type.BLUE, cardValue: Value.DRAW_TWO },
];

const initialHand: Card[] = bluePool.slice(0, 7).map((c, i) => ({
    ...c,
    id: `init-${i}`,
}));

export default function App() {
    const [hand, setHand] = useState<Card[]>(initialHand);
    const [topCard, setTopCard] = useState<Card>(bluePool[0]);

    const handlePlayCard = (card: Card, index: number) => {
        setTopCard(card);
        setHand((prev) => prev.filter((_, i) => i !== index));
    };

    const handleDrawCard = () => {
        const randomCard = bluePool[Math.floor(Math.random() * bluePool.length)];
        setHand((prev) => [...prev, { ...randomCard, id: crypto.randomUUID() }]);
    };

    return (
        <div className="h-screen w-screen overflow-hidden bg-slate-900 grid grid-rows-[auto_1fr_auto] select-none">
            {/* Top Bar (Opponents / Controls) */}
            <header className="px-6 py-4 flex items-center justify-between border-b border-white/10">
                <h1 className="text-white text-lg font-bold tracking-wide">
                    Uno ActiveGame Preview
                </h1>
                <button
                    onClick={handleDrawCard}
                    className="px-4 py-1.5 rounded-lg bg-blue-600 hover:bg-blue-500 text-white text-sm font-semibold cursor-pointer"
                >
                    + Draw Card ({hand.length})
                </button>
            </header>

            {/* Center Table (Discard Pile) */}
            <main className="min-h-0 flex items-center justify-center">
                <div className="flex flex-col items-center gap-2">
          <span className="text-xs uppercase tracking-widest text-slate-400">
            Top Card
          </span>
                    <UnoCard card={topCard} size="lg" disabled />
                </div>
            </main>

            {/* Bottom PlayerView Hand */}
            <footer className="w-full">
                <HandCarousel cards={hand} onPlayCard={handlePlayCard} />
            </footer>
        </div>
    );
}