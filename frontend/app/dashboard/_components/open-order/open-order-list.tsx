import { CardContent } from "@/components/ui/card";
import OpenOrderItem from "./open-order-item";

export default function OpenOrderList() {
  return (
    <CardContent className="flex flex-col gap-3">
      <OpenOrderItem />
      <OpenOrderItem />
    </CardContent>
  );
}
