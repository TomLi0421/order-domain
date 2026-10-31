export interface Trade {
  tradeId: number;
  symbol: string;
  buyOrderId: number;
  sellOrderId: number;
  buyerAccountId: number;
  sellerAccountId: number;
  quantity: number;
  price: number;
  timestamp: number;
}
