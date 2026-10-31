import { CardContent } from "@/components/ui/card";

export default function OrderBookLevels() {
  return (
    <CardContent className="flex justify-between items-center px-6.5">
      <div className="flex gap-2">
        <span className="text-xs font-medium text-muted-foreground">Side</span>
        <span className="text-xs font-medium text-muted-foreground">Price</span>
        <span className="text-xs font-medium text-muted-foreground">Qty</span>
      </div>

      <span className="text-xs font-medium text-muted-foreground">Orders</span>
    </CardContent>
  );
}
