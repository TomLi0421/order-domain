import { fetchAccounts } from "../../lib/account/account";
import HeaderBar from "./headerBar";

export default async function Header() {
  const accounts = await fetchAccounts();

  return (
    <header className="px-4 py-3 border-b border-border bg-card">
      <HeaderBar accounts={accounts} />
    </header>
  );
}
