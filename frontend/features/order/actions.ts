"use server";

import { revalidatePath } from "next/cache";
import {
  CancelOrderRequest,
  CancelOrderResponse,
  CreateOrderRequest,
  CreateOrderResponse,
} from "./types";

export async function createOrder(
  request: CreateOrderRequest,
): Promise<CreateOrderResponse | null> {
  const res = await fetch(`${process.env.API_BASE_URL}/api/v1/orders`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(request),
  });

  if (res.ok) {
    const accounts = await res.json();
    revalidatePath("/dashboard", "layout");
    return accounts;
  }

  return null;
}

export async function cancelOrder(
  request: CancelOrderRequest,
): Promise<CancelOrderResponse | null> {
  const { orderId, accountId } = request;

  const res = await fetch(
    `${process.env.API_BASE_URL}/api/v1/orders/${orderId}`,
    {
      method: "DELETE",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ accountId }),
    },
  );

  if (res.ok) {
    const order = await res.json();
    revalidatePath("/dashboard", "layout");
    return order;
  }

  return null;
}
