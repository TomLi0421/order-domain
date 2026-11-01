"use client";

import { depositToAccount } from "@/features/account/actions";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { z } from "zod";
import { Controller, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

interface AccountDepositProps {
  accountId: number | null;
}

const amountSchema = z.object({
  accountId: z.number().nullable(),
  amount: z.number().min(1).nullable(),
});

type AmountFormValues = z.infer<typeof amountSchema>;

export default function AccountDeposit({ accountId }: AccountDepositProps) {
  const { control, handleSubmit } = useForm<AmountFormValues>({
    resolver: zodResolver(amountSchema),
    defaultValues: {
      accountId: accountId ?? null,
      amount: null,
    },
  });

  const onSubmit = async (data: AmountFormValues) => {
    if (accountId === null || data.amount == null) return;

    const res = await depositToAccount({
      accountId,
      amount: data.amount,
    });

    if (!res.ok) {
      return;
    }
  };

  return (
    <form className="flex gap-2" onSubmit={handleSubmit(onSubmit)}>
      <Controller
        name="amount"
        control={control}
        render={({ field }) => (
          <Input
            {...field}
            value={field.value ?? ""}
            onChange={(event) => {
              const value = event.target.valueAsNumber;
              field.onChange(
                event.target.value === "" || Number.isNaN(value) ? null : value,
              );
            }}
            id="amount"
            type="number"
            placeholder="Amount"
            className="rounded-md border border-border bg-input text-xs lg:w-25"
            aria-label="Amount"
            min={1}
            step={0.01}
          />
        )}
      />

      <Button type="submit" className="px-4 py-2 rounded-md cursor-pointer">
        Deposit
      </Button>
    </form>
  );
}
