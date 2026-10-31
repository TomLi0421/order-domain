"use server";

import { revalidatePath } from "next/cache";

interface DepositRequest {
  accountId: number;
  amount: number;
}

export async function depositToAccount(request: DepositRequest) {
  const { accountId, amount } = request;

  const res = await fetch(
    `${process.env.API_BASE_URL}/api/v1/accounts/${accountId}/deposits`,
    {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ amount }),
    },
  );

  if (!res.ok) {
    return { ok: false as const, status: res.status };
  }

  revalidatePath("/dashboard", "layout");
  return { ok: true as const };
}
