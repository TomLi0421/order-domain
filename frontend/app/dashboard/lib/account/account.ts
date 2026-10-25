import { Order } from "../order/order";

export interface UserAccount {
  holderName: string;
  accountId: number;
  cashBalance: number;
  orders: Order[];
  reservedBalance: number;
}

export interface DepositRequest {
  accountId: number;
  amount: number;
}

const API_BASE_URL = process.env.API_BASE_URL;

export const fetchAccounts = async (): Promise<UserAccount[]> => {
  const res = await fetch(`${API_BASE_URL}/api/v1/accounts`);

  if (res.ok) {
    const accounts = await res.json();
    return accounts;
  }

  return [];
};

export const depositToAccount = async (
  request: DepositRequest,
): Promise<boolean> => {
  const { accountId, amount } = request;

  const res = await fetch(
    `${API_BASE_URL}/api/v1/accounts/${accountId}/deposit`,
    {
      method: "POST",
      body: JSON.stringify({ amount }),
    },
  );

  const isSuccess = await res.json();

  return isSuccess;
};
