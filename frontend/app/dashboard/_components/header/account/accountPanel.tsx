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
  const [selectedUserAccount, setSelectedUserAccount] =
    useState<UserAccount | null>(accounts ? accounts[0] : null);

  return (
    <>
      <AccountCombobox
        accounts={accounts}
        selectedUserAccount={selectedUserAccount}
        setSelectedUserAccount={setSelectedUserAccount}
      />
      <AccountBalance
        cashBalance={selectedUserAccount?.cashBalance ?? 0}
        reservedBalance={selectedUserAccount?.reservedBalance ?? 0}
      />
      <AccountDeposit />
    </>
  );
}
