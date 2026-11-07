import { Item, ItemContent } from "@/components/ui/item";

interface TradesHistoryItemProps {
  dateTimeEpoch: number;
  price: number;
  quantity: number;
  buyerAccountId: number;
  sellerAccountId: number;
}

export default function TradesHistoryItem({
  dateTimeEpoch,
  price,
  quantity,
  buyerAccountId,
  sellerAccountId,
}: TradesHistoryItemProps) {
  const dateTime = new Date(dateTimeEpoch).toLocaleTimeString(undefined, {
    hour12: false,
  });

  return (
    <Item variant="muted" className="bg-input">
      <ItemContent className="flex flex-row items-center gap-2">
        <span className="text-xs font-normal w-48">{dateTime}</span>
        <span className="text-xs font-normal w-12">{price.toFixed(2)}</span>
        <span className="text-xs font-normal text-foreground w-12">
          {quantity}
        </span>
        <span className="text-xs font-normal text-muted-foreground w-12">
          #{buyerAccountId}
        </span>
        <span className="text-xs font-normal text-muted-foreground w-12">
          #{sellerAccountId}
        </span>
      </ItemContent>
    </Item>
  );
}
