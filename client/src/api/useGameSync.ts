import { useCallback, useEffect, useMemo, useState } from "react";
import type { Card } from "../models/Card";
import { fetchState, toClientCard } from "./gameAPI";
import type { ServerGameState } from "./gameAPI";

export function useGameSync(username: string | null, intervalMs = 1000) {
    const [state, setState] = useState<ServerGameState | null>(null);
    const [error, setError] = useState<string | null>(null);

    const refresh = useCallback(async () => {
        try {
            setState(await fetchState());
            setError(null);
        } catch (e) {
            console.error("sync failed:", e);
            setError(e instanceof Error ? e.message : String(e));
        }
    }, []);

    useEffect(() => {
        refresh();
        const id = setInterval(refresh, intervalMs);
        return () => clearInterval(id);
    }, [refresh, intervalMs]);

    // Your hand comes out of the same /state response
    const hand: Card[] = useMemo(() => {
        const me = state?.players.find((p) => p.username === username);
        return (me?.hand ?? []).map((c, i) =>
            toClientCard(c, `hand-${i}-${c.color}-${c.symbol}`)
        );
    }, [state, username]);

    return { state, hand, error, refresh };
}