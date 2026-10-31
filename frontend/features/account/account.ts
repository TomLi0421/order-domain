import { UserAccount } from "./types";

export async function fetchAccounts(): Promise<UserAccount[]> {
  const res = await fetch(`${process.env.API_BASE_URL}/api/v1/accounts`);

  if (res.ok) {
    const accounts = await res.json();
    return accounts;
  }

  return [];
}
