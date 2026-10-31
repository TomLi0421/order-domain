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

export enum OrderSide {
  BUY = "BUY",
  SELL = "SELL",
}

enum OrderStatus {
  PENDING = "PENDING",
  FILLED = "FILLED",
  CANCELLED = "CANCELLED",
}
