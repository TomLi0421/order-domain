import { CreateOrderRequest, CreateOrderResponse } from "./types";

export async function createOrder(
  request: CreateOrderRequest,
): Promise<CreateOrderResponse | null> {
  const res = await fetch(`${process.env.API_BASE_URL}/api/v1/orders`, {
    method: "POST",
    body: JSON.stringify(request),
  });

  if (res.ok) {
    const accounts = await res.json();
    return accounts;
  }

  return null;
}
