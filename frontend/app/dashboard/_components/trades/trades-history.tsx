import { CardContent } from "@/components/ui/card";
import TradesHistoryItem from "./trades-history-item";

export default function TradesHistory() {
  return (
    <CardContent className="flex flex-col gap-3">
      <div className="flex items-center gap-2 px-2.5">
        <span className="text-xs font-medium text-muted-foreground w-14">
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

      <TradesHistoryItem />
    </CardContent>
  );
}
