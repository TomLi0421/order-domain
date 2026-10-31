"use client";

import { useState } from "react";
import ThemeTabs from "./theme/themeTabs";
import UnderlyingBadge from "./underlying-bage/underlying-badge";
import AccountCombobox from "./account/account-combobox";
import AccountBalance from "./account/account-balance";
import AccountDeposit from "./account/account-deposit";
import { UserAccount } from "@/features/account/types";

interface HeaderBarProps {
  accounts: UserAccount[];
}

export default function HeaderBar(props: HeaderBarProps) {
  const { accounts } = props;
  const [selectedUserAccountId, setSelectedUserAccountId] = useState<
    number | null
  >(accounts.length > 0 ? accounts[0].accountId : null);

  const selectedUserAccount =
    accounts.find((account) => account.accountId === selectedUserAccountId) ??
    null;

  return (
    <div className="flex flex-col gap-2.5 lg:flex-row lg:items-center">
      <div className="flex gap-2.5 items-center">
        <h1 className="font-semibold text-base text-foreground">Order Desk</h1>
        <UnderlyingBadge />
      </div>

      {/* Theme tabs */}
      <div className="lg:order-4 lg:ml-auto">
        <ThemeTabs />
      </div>

      {/* Account selector */}
      <AccountCombobox
        accounts={accounts}
        selectedUserAccount={selectedUserAccount}
        setSelectedUserAccountId={setSelectedUserAccountId}
      />

      {/* Account balance */}
      <AccountBalance
        cashBalance={selectedUserAccount?.cashBalance ?? 0}
        reservedBalance={selectedUserAccount?.reservedBalance ?? 0}
      />

      {/* Account deposit */}
      <div className="lg:order-5">
        <AccountDeposit accountId={selectedUserAccount?.accountId ?? null} />
      </div>
    </div>
  );
}
