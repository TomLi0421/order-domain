import { Badge } from "@/components/ui/badge";

interface AccountBalanceProps {
  cashBalance: number;
  reservedBalance: number;
}

export default function AccountBalance(props: AccountBalanceProps) {
  const { cashBalance, reservedBalance } = props;

  return (
    <div className="grid grid-cols-2 gap-2 lg:flex lg:shrink-0">
      <Badge
        variant="outline"
        className="h-auto py-1.5 px-3 rounded-md border border-border bg-input font-normal text-xs w-full lg:w-auto"
      >
        <span className="text-muted-foreground">Available</span>
        <span className="text-primary">{cashBalance}</span>
      </Badge>

      <Badge
        variant="outline"
        className="h-auto py-1.5 px-3 rounded-md border border-border bg-input font-normal text-xs w-full lg:w-auto"
      >
        <span className="text-muted-foreground">Reserved</span>
        <span className="text-primary">{reservedBalance}</span>
      </Badge>
    </div>
  );
}
