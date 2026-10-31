import { Button } from "@/components/ui/button";
import { Card, CardHeader, CardTitle, CardFooter } from "@/components/ui/card";
import OpenOrderList from "./open-order-list";

export default function OpenOrder() {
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
      <OpenOrderList />
      <CardFooter className="border-t-0 pt-0 text-[10px] font-normal text-muted-foreground">
        Account.orders map (orderId → Order)
      </CardFooter>
    </Card>
  );
}
