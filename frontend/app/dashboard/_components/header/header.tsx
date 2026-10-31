import { fetchAccounts } from "@/features/account/account";
import HeaderBar from "./header-bar";

export default async function Header() {
  const accounts = await fetchAccounts();

  return (
    <header className="px-4 py-3 border-b border-border bg-card">
      <HeaderBar accounts={accounts} />
    </header>
  );
}
