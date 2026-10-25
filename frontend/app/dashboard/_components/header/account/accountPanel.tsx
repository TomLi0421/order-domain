"use client";

import { UserAccount } from "@/app/dashboard/lib/account/account";
import AccountBalance from "./accountBalance";
import AccountCombobox from "./accountCombobox";
import { useState } from "react";
import AccountDeposit from "./accountDeposit";

interface AccountPanelProps {
  accounts: UserAccount[];
}

export default function AccountPanel(props: AccountPanelProps) {
  const { accounts } = props;
  const [selectedUserAccountId, setSelectedUserAccountId] = useState<
    number | null
  >(accounts.length > 0 ? accounts[0].accountId : null);

  const selectedUserAccount =
    accounts.find((account) => account.accountId === selectedUserAccountId) ??
    null;

  return (
    <>
      <AccountCombobox
        accounts={accounts}
        selectedUserAccount={selectedUserAccount}
        setSelectedUserAccountId={setSelectedUserAccountId}
      />
      <AccountBalance
        cashBalance={selectedUserAccount?.cashBalance ?? 0}
        reservedBalance={selectedUserAccount?.reservedBalance ?? 0}
      />
      <AccountDeposit accountId={selectedUserAccount?.accountId ?? null} />
    </>
  );
}
