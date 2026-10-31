import { Order } from "../order/types";

export interface UserAccount {
  holderName: string;
  accountId: number;
  cashBalance: number;
  orders: Order[];
  reservedBalance: number;
}
