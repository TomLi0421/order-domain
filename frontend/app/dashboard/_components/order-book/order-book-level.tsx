import { Item, ItemContent } from "@/components/ui/item";

export default function OrderBookLevel() {
  return (
    <Item variant="muted" className="bg-input">
      <ItemContent className="flex flex-row justify-between items-center">
        <div className="flex gap-2">
          <span className="text-xs font-semibold uppercase w-9">Ask</span>
          <span className="text-xs font-semibold w-13">150.00</span>
          <span className="text-xs font-normal text-foreground w-7">10</span>
        </div>

        <span className="text-xs font-normal text-muted-foreground w-18 text-right">
          #10002 x10
        </span>
      </ItemContent>
    </Item>
  );
}
