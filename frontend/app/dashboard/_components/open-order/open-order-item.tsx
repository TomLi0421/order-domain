import { Item, ItemContent } from "@/components/ui/item";
import { Order } from "@/features/order/types";

interface OpenOrderItemProps {
  order: Order;
}

export default function OpenOrderItem({ order }: OpenOrderItemProps) {
  const { orderId, symbol, side, quantity, price, status, timestamp } = order;

  return (
    <Item className="bg-input">
      <ItemContent className="flex flex-row justify-between items-center">
        <div className="flex gap-2">
          <span className="text-xs font-medium text-foreground">
            #{orderId}
          </span>
          <span className="text-xs font-semibold uppercase">Ask</span>
          <span className="text-xs font-normal text-muted-foreground">
            10 @ 148.00
          </span>
        </div>
        <span className="text-xs font-medium text-primary uppercase">
          pending
        </span>
      </ItemContent>
    </Item>
  );
}
