import { OrderBookResponse } from "./types";

export async function getOrderBook(symbol: string): Promise<OrderBookResponse> {
  const res = await fetch(`${process.env.API_BASE_URL}/api/v1/books/${symbol}`);

  if (res.ok) {
    const orderBook = await res.json();
    return orderBook;
  }

  return {
    symbol,
    bids: [],
    asks: [],
  };
}
