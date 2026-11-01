import { Button } from "@/components/ui/button";
import { Card, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import OrderBookLevels from "./order-book-levels";

export default function OrderBook() {
  return (
    <Card className="border-border">
      <CardHeader className="flex justify-between items-center">
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          Order book - AAPL
        </CardTitle>
        <Button className="py-2 px-4 rounded-md text-xs bg-primary font-semibold cursor-pointer">
          Match Now
        </Button>
      </CardHeader>

      <OrderBookLevels />

      <CardFooter className="border-t-0 pt-0 ">
        <p className="text-[10px] font-normal text-muted-foreground">
          Nested Map · non-crossing sample
        </p>
      </CardFooter>
    </Card>
  );
}
