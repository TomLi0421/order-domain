import { AccountProvider } from "@/context/AccountContext";
import { fetchAccounts } from "@/features/account/account";
import { ReactNode } from "react";
import Header from "./_components/header/header";

export default async function DashboardShell({
  children,
}: {
  children: ReactNode;
}) {
  const accounts = await fetchAccounts();

  return (
    <AccountProvider
      accounts={accounts}
      accountId={accounts.length > 0 ? accounts[0].accountId : null}
    >
      <Header />
      {children}
    </AccountProvider>
  );
}
