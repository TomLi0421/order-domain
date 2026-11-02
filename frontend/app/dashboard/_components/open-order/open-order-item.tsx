import { Item, ItemContent } from "@/components/ui/item";
import { Order, OrderSide } from "@/features/order/types";
import { cn } from "cn";

interface OpenOrderItemProps {
  order: Order;
}

export default function OpenOrderItem({ order }: OpenOrderItemProps) {
  const { orderId, symbol, side, quantity, price, status, timestamp } = order;
  const formattedPrice = new Intl.NumberFormat("en-US", {
    style: "decimal",
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(price);

  return (
    <Item className="bg-input">
      <ItemContent className="flex flex-row justify-between items-center">
        <div className="flex gap-2">
          <span className="text-xs font-medium text-foreground">
            #{orderId}
          </span>
          <span
            className={cn(
              "text-xs font-semibold uppercase",
              side === OrderSide.BUY ? "text-buy" : "text-sell",
            )}
          >
            {side}
          </span>
          <span className="text-xs font-normal text-muted-foreground">
            {quantity} @ {formattedPrice}
          </span>
        </div>
        <span className="text-xs font-medium text-primary uppercase">
          {status}
        </span>
      </ItemContent>
    </Item>
  );
}
