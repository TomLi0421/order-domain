import { Order } from "../order/order";

export interface UserAccount {
  holderName: string;
  accountId: number;
  cashBalance: number;
  orders: Order[];
  reservedBalance: number;
}

export async function fetchAccounts(): Promise<UserAccount[]> {
  const res = await fetch(`${process.env.API_BASE_URL}/api/v1/accounts1`);

  if (res.ok) {
    const accounts = await res.json();
    return accounts;
  }

  return [];
}
