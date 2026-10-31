"use client";

import { depositToAccount } from "@/features/account/actions";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useState } from "react";
import { z } from "zod";

interface AccountDepositProps {
  accountId: number | null;
}

const AmountSchema = z.object({
  accountId: z.number(),
  amount: z.number().min(1),
});

export default function AccountDeposit(props: AccountDepositProps) {
  const { accountId } = props;
  const [amount, setAmount] = useState("");

  const handleDeposit = async () => {
    if (accountId === null) {
      return;
    }

    const amountNumber = Number(amount);
    const result = AmountSchema.safeParse({ accountId, amount: amountNumber });

    if (!result.success) {
      return;
    }

    const res = await depositToAccount({ accountId, amount: amountNumber });

    if (!res.ok) {
      return;
    }

    setAmount("");
  };

  return (
    <div className="flex gap-2">
      <Input
        id="amount"
        type="number"
        placeholder="Amount"
        className="rounded-md border border-border bg-input text-xs lg:w-25"
        value={amount}
        onChange={(e) => setAmount(e.target.value)}
        aria-label="Amount"
        min={0}
        step={0.01}
      />
      <Button
        className="px-4 py-2 rounded-md cursor-pointer"
        onClick={handleDeposit}
      >
        Deposit
      </Button>
    </div>
  );
}
