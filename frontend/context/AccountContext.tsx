"use client";

import { createContext, ReactNode, useState } from "react";

interface AccountContextType {
  accountId: number | null;
  setAccountId: (accountId: number) => void;
}

const AccountContext = createContext<AccountContextType | null>(null);

const AccountProvider = ({ children }: { children: ReactNode }) => {
  const [accountId, setAccountId] = useState<number | null>(null);

  return (
    <AccountContext.Provider value={{ accountId, setAccountId }}>
      {children}
    </AccountContext.Provider>
  );
};

export { AccountContext, AccountProvider };
