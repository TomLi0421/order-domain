import { Item, ItemContent } from "@/components/ui/item";

export default function OpenOrderItem() {
  return (
    <Item className="bg-[#F1F5F9]">
      <ItemContent className="flex flex-row justify-between items-center">
        <div className="flex gap-2">
          <span className="text-xs font-medium text-foreground">#1001</span>
          <span className="text-xs font-semibold uppercase">Ask</span>
          <span className="text-xs font-normal text-muted-foreground">
            10 @ 148.00
          </span>
        </div>
        <span className="text-xs font-medium text-primary uppercase">
          pending
        </span>
      </ItemContent>
    </Item>
  );
}
