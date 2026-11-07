import { Badge } from "@/components/ui/badge";

export default function UnderlyingBadge() {
  return (
    <Badge
      variant="outline"
      className="h-auto py-1.5 px-3 rounded-md border border-border bg-input font-medium text-xs"
    >
      <span className="text-muted-foreground">Symbol</span>
      <span className="text-primary">AAPL</span>
    </Badge>
  );
}
