"use client";

import { CardContent } from "@/components/ui/card";
import OpenOrderItem from "./open-order-item";
import { useAccount } from "@/context/AccountContext";

export default function OpenOrderList() {
  const { accounts, accountId } = useAccount();
  const account = accounts.find((account) => account.accountId === accountId);

  if (!account) return null;

  return (
    <CardContent className="flex flex-col gap-3">
      {/* {account.orders.map((order) => (
        <OpenOrderItem key={order.orderId} order={order} />
      ))} */}
    </CardContent>
  );
}
