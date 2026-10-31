"use client";

import { UserAccount } from "@/app/dashboard/lib/account/account";
import { Button } from "@/components/ui/button";
import {
  Combobox,
  ComboboxContent,
  ComboboxEmpty,
  ComboboxItem,
  ComboboxList,
  ComboboxTrigger,
  ComboboxValue,
} from "@/components/ui/combobox";
import { useState } from "react";

interface AccountComboboxProps {
  accounts: UserAccount[];
  selectedUserAccount: UserAccount | null;
  setSelectedUserAccountId: (accountId: number) => void;
}

function formatAccount(account: UserAccount) {
  return `${account.holderName} · ${account.accountId}`;
}

export default function AccountCombobox(props: AccountComboboxProps) {
  const { accounts, selectedUserAccount, setSelectedUserAccountId } = props;
  const [accountMenuOpen, setAccountMenuOpen] = useState(false);

  return (
    <Combobox
      items={accounts}
      value={selectedUserAccount}
      open={accountMenuOpen}
      onOpenChange={setAccountMenuOpen}
      onValueChange={(account) => {
        if (account) setSelectedUserAccountId(account.accountId);
      }}
      itemToStringLabel={formatAccount}
      itemToStringValue={(account) => String(account.accountId)}
      isItemEqualToValue={(a, b) => a.accountId === b.accountId}
      filter={null}
    >
      <ComboboxTrigger
        render={
          <Button
            variant="outline"
            className="h-auto w-full justify-center gap-2 overflow-hidden rounded-md border-border! bg-input! py-1.5 px-3 text-xs font-normal shadow-none hover:bg-input! hover:text-foreground aria-expanded:bg-input! aria-expanded:text-foreground [&>svg]:hidden lg:w-auto"
          />
        }
      >
        <span className="text-[11px] font-normal text-muted-foreground">
          Account
        </span>
        <ComboboxValue>
          {(account: UserAccount | null) => (
            <span className="text-xs font-medium text-foreground">
              {account ? formatAccount(account) : "Select account"}{" "}
              {accountMenuOpen ? "▴" : "▾"}
            </span>
          )}
        </ComboboxValue>
      </ComboboxTrigger>

      <ComboboxContent
        sideOffset={4}
        className="w-(--anchor-width) min-w-(--anchor-width) max-w-(--anchor-width) overflow-hidden py-1"
      >
        <p className="px-3 py-1 text-[10px] font-normal text-muted-foreground">
          Switch account
        </p>
        <ComboboxEmpty className="px-3 py-1 text-[10px] font-normal text-muted-foreground">
          No accounts found.
        </ComboboxEmpty>
        <ComboboxList className="max-h-none p-0">
          {accounts.map((account) => (
            <ComboboxItem
              key={account.accountId}
              value={account}
              className="rounded-none py-2 pr-3 pl-3 text-xs font-normal data-selected:font-medium [&>span]:right-3 [&_svg]:size-[11px]! [&_svg]:text-primary"
            >
              {formatAccount(account)}
            </ComboboxItem>
          ))}
        </ComboboxList>
      </ComboboxContent>
    </Combobox>
  );
}
