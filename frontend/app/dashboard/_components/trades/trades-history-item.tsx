import { Item, ItemContent } from "@/components/ui/item";

export default function TradesHistoryItem() {
  return (
    <Item variant="muted" className="bg-[#F1F5F9]">
      <ItemContent className="flex flex-row items-center gap-2">
        <span className="text-xs font-normal w-14">21:18:42</span>
        <span className="text-xs font-normal w-12">150.00</span>
        <span className="text-xs font-normal text-foreground w-12">10</span>
        <span className="text-xs font-normal text-muted-foreground w-12">
          1001
        </span>
        <span className="text-xs font-normal text-muted-foreground w-12">
          1002
        </span>
      </ItemContent>
    </Item>
  );
}
