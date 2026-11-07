import { Item, ItemContent } from "@/components/ui/item";
import { OrderSide } from "@/features/order/types";
import { cn } from "cn";

interface OrderBookLevelProps {
  side: OrderSide;
  price: string;
  quantity: number;
  orders: Record<string, number>;
}

export default function OrderBookLevel({
  side,
  price,
  quantity,
  orders,
}: OrderBookLevelProps) {
  const orderLabels = Object.entries(orders)
    .map(([orderId]) => `#${orderId}`)
    .join(" ");

  return (
    <Item variant="muted" className="bg-input">
      <ItemContent className="flex flex-row justify-between items-center">
        <div className="flex gap-2">
          <span
            className={cn(
              "text-xs font-semibold uppercase",
              side === OrderSide.BUY ? "text-buy" : "text-sell",
            )}
          >
            {side}
          </span>
          <span className="text-xs font-semibold w-13">{price}</span>
          <span className="text-xs font-normal text-foreground w-7">
            {quantity}
          </span>
        </div>

        <span className="text-xs font-normal text-muted-foreground w-18 text-right">
          {orderLabels}
        </span>
      </ItemContent>
    </Item>
  );
}
