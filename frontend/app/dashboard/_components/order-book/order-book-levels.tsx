import { CardContent } from "@/components/ui/card";
import OrderBookLevel from "./order-book-level";
import { getOrderBook } from "@/features/order/order";
import { OrderSide } from "@/features/order/types";

type PriceLevel = Record<number, Record<number, number>>;

function parsePriceLevel(level: PriceLevel) {
  const [priceKey] = Object.keys(level);
  const orders = (level as Record<string, Record<string, number>>)[priceKey];
  const quantity = Object.values(orders).reduce((sum, qty) => sum + qty, 0);

  return {
    price: priceKey,
    quantity,
    orders,
  };
}

export default async function OrderBookLevels() {
  const res = await getOrderBook("AAPL");
  const asks = res.asks.map(parsePriceLevel);
  const bids = res.bids.map(parsePriceLevel);

  return (
    <CardContent className="flex flex-col gap-3">
      <div className="flex justify-between items-center px-2.5">
        <div className="flex gap-2">
          <span className="text-xs font-medium text-muted-foreground w-9">
            Side
          </span>
          <span className="text-xs font-medium text-muted-foreground w-13">
            Price
          </span>
          <span className="text-xs font-medium text-muted-foreground w-7">
            Qty
          </span>
        </div>

        <span className="text-xs font-medium text-muted-foreground w-18 text-right">
          Orders
        </span>
      </div>

      {[...asks].reverse().map((ask) => (
        <OrderBookLevel
          key={`ask-${ask.price}`}
          side={OrderSide.SELL}
          price={ask.price}
          quantity={ask.quantity}
          orders={ask.orders}
        />
      ))}

      {bids.map((bid) => (
        <OrderBookLevel
          key={`bid-${bid.price}`}
          side={OrderSide.BUY}
          price={bid.price}
          quantity={bid.quantity}
          orders={bid.orders}
        />
      ))}
    </CardContent>
  );
}
