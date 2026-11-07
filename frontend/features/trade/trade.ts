import { Trade } from "./types";

export async function getTrades(symbol: string): Promise<Trade[]> {
  const res = await fetch(
    `${process.env.API_BASE_URL}/api/v1/trades/${symbol}`,
  );

  if (res.ok) {
    const trades = await res.json();
    return trades;
  }

  return [];
}
