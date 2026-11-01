import { Item, ItemContent } from "@/components/ui/item";

export default function OrderBookLevel() {
  return (
    <Item variant="muted" className="bg-[#F1F5F9]">
      <ItemContent className="flex flex-row justify-between items-center">
        <div className="flex gap-2">
          <span className="text-xs font-semibold uppercase">Ask</span>
          <span className="text-xs font-semibold">150.00</span>
          <span className="text-xs font-normal text-foreground">10</span>
        </div>

        <span className="text-xs font-normal text-muted-foreground">
          #10002 x10
        </span>
      </ItemContent>
    </Item>
  );
}
