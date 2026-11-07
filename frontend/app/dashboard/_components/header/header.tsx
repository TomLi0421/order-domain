"use client";

import { useAccount } from "@/context/AccountContext";
import UnderlyingBadge from "./underlying-bage/underlying-badge";
import ThemeTabs from "./theme/themeTabs";
import AccountCombobox from "./account/account-combobox";
import AccountBalance from "./account/account-balance";
import AccountDeposit from "./account/account-deposit";

export default function Header() {
  const { accounts, accountId } = useAccount();
  const selectedUserAccount =
    accounts.find((account) => account.accountId === accountId) ?? null;

  return (
    <div className="flex flex-col gap-2.5 px-4 py-3 lg:flex-row lg:items-center">
      <div className="flex gap-2.5 items-center">
        <h1 className="font-semibold text-base text-foreground">Order Desk</h1>
        <UnderlyingBadge />
      </div>

      {/* Theme tabs */}
      <div className="lg:order-4 lg:ml-auto">
        <ThemeTabs />
      </div>

      {/* Account selector */}
      <AccountCombobox selectedUserAccount={selectedUserAccount} />

      {/* Account balance */}
      <AccountBalance
        cashBalance={selectedUserAccount?.cashBalance ?? 0}
        reservedBalance={selectedUserAccount?.reservedBalance ?? 0}
      />

      {/* Account deposit */}
      <div className="lg:order-5">
        <AccountDeposit />
      </div>
    </div>
  );
}
