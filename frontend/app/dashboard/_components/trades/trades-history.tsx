import { CardContent } from "@/components/ui/card";
import TradesHistoryItem from "./trades-history-item";
import { getTrades } from "@/features/trade/trade";

export default async function TradesHistory() {
  const trades = await getTrades("AAPL");
  return (
    <CardContent className="flex flex-col gap-3">
      <div className="flex items-center gap-2 px-2.5">
        <span className="text-xs font-medium text-muted-foreground w-48">
          Time
        </span>
        <span className="text-xs font-medium text-muted-foreground w-12">
          Price
        </span>
        <span className="text-xs font-medium text-muted-foreground w-12">
          Qty
        </span>
        <span className="text-xs font-medium text-muted-foreground w-12">
          Buyer
        </span>
        <span className="text-xs font-medium text-muted-foreground w-12">
          Seller
        </span>
      </div>

      {trades.map((trade) => (
        <TradesHistoryItem
          key={trade.tradeId}
          dateTimeEpoch={trade.timestamp}
          price={trade.price}
          quantity={trade.quantity}
          buyerAccountId={trade.buyerAccountId}
          sellerAccountId={trade.sellerAccountId}
        />
      ))}
    </CardContent>
  );
}
