import { Badge } from "@/components/ui/badge";
import { fetchAccounts } from "../../lib/account/account";
import ThemeTabs from "./theme/themeTabs";
import AccountPanel from "./account/accountPanel";

export default async function Header() {
  const accounts = await fetchAccounts();

  return (
    <header className="px-4 py-3 border-b border-border bg-card flex flex-col gap-2.5">
      <div className="flex gap-2.5 items-center ">
        <h1 className="font-semibold text-base text-foreground">Order Desk</h1>
        <Badge
          variant="outline"
          className="h-auto py-1.5 px-3 rounded-md border border-border bg-input font-medium text-xs"
        >
          <span className="text-muted-foreground">Symbol</span>
          <span className="text-primary">AAPL</span>
        </Badge>
      </div>

      <ThemeTabs />
      <AccountPanel accounts={accounts} />
    </header>
  );
}
