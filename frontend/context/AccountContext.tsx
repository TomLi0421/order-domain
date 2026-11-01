"use client";

import { UserAccount } from "@/features/account/types";
import { createContext, ReactNode, use, useState } from "react";

interface AccountContextType {
  accounts: UserAccount[];
  accountId: number | null;
  setAccountId: (accountId: number) => void;
}

const AccountContext = createContext<AccountContextType | undefined>(undefined);

const AccountProvider = ({
  accounts,
  children,
}: {
  accounts: UserAccount[];
  accountId: number | null;
  children: ReactNode;
}) => {
  const [accountId, setAccountId] = useState(
    accounts.length > 0 ? accounts[0].accountId : null,
  );

  return (
    <AccountContext.Provider value={{ accounts, accountId, setAccountId }}>
      {children}
    </AccountContext.Provider>
  );
};

const useAccount = () => {
  const context = use(AccountContext);

  if (!context) {
    throw new Error("useAccount must be used within AccountProvider");
  }

  return context;
};

export { AccountContext, AccountProvider, useAccount };
