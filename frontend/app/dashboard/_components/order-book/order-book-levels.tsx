import { CardContent } from "@/components/ui/card";
import OrderBookLevel from "./order-book-level";

export default function OrderBookLevels() {
  return (
    <CardContent className="flex flex-col gap-3">
      <div className="flex justify-between items-center px-2.5">
        <div className="flex gap-2">
          <span className="text-xs font-medium text-muted-foreground">
            Side
          </span>
          <span className="text-xs font-medium text-muted-foreground">
            Price
          </span>
          <span className="text-xs font-medium text-muted-foreground">Qty</span>
        </div>

        <span className="text-xs font-medium text-muted-foreground">
          Orders
        </span>
      </div>

      <OrderBookLevel />
      <OrderBookLevel />
    </CardContent>
  );
}
