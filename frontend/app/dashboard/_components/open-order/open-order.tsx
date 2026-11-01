import { Card, CardHeader, CardTitle, CardFooter } from "@/components/ui/card";
import OpenOrderList from "./open-order-list";

export default function OpenOrder() {
  return (
    <Card className="border-border">
      <CardHeader className="flex justify-between items-center">
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          My orders
        </CardTitle>
      </CardHeader>
      <OpenOrderList />
      <CardFooter className="border-t-0 pt-0 text-[10px] font-normal text-muted-foreground">
        Account.orders map (orderId → Order)
      </CardFooter>
    </Card>
  );
}
