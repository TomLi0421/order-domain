import { Card, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import TradesHistory from "./trades-history";
import { Suspense } from "react";

export default function Trades() {
  return (
    <Card>
      <CardHeader>
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          TAPE · TRADES
        </CardTitle>
      </CardHeader>

      <Suspense fallback={<div>Loading...</div>}>
        <TradesHistory />
      </Suspense>

      <CardFooter className="border-t-0 pt-0">
        <p className="text-[10px] font-normal text-muted-foreground">
          Sample · GET /trades (empty ok)
        </p>
      </CardFooter>
    </Card>
  );
}
