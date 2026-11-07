import { Trade } from "../trade/types";

export interface Order {
  orderId: number;
  accountId: number;
  symbol: string;
  side: OrderSide;
  quantity: number;
  price: number;
  status: OrderStatus;
  timestamp: number;
}

export interface CreateOrderRequest {
  accountId: number;
  symbol: string;
  side: OrderSide;
  quantity: number;
  price: number;
}

export interface CreateOrderResponse {
  trades: Trade[];
  order: Order;
}

export interface CancelOrderRequest {
  orderId: number;
  accountId: number;
}

export interface CancelOrderResponse {
  order: Order;
}

export interface OrderBookResponse {
  symbol: string;
  bids: Record<number, Record<number, number>>[];
  asks: Record<number, Record<number, number>>[];
}

export enum OrderSide {
  BUY = "BUY",
  SELL = "SELL",
}

enum OrderStatus {
  PENDING = "PENDING",
  FILLED = "FILLED",
  CANCELLED = "CANCELLED",
}
