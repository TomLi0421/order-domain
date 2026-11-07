import { Card, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import OrderBookLevels from "./order-book-levels";
import { Suspense } from "react";

export default function OrderBook() {
  return (
    <Card className="border-border">
      <CardHeader className="flex justify-between items-center">
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          Order book - AAPL
        </CardTitle>
      </CardHeader>

      <Suspense fallback={<div>Loading...</div>}>
        <OrderBookLevels />
      </Suspense>

      <CardFooter className="border-t-0 pt-0 ">
        <p className="text-[10px] font-normal text-muted-foreground">
          Nested Map · non-crossing sample
        </p>
      </CardFooter>
    </Card>
  );
}
