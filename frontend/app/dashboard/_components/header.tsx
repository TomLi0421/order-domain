"use client";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Combobox,
  ComboboxContent,
  ComboboxItem,
  ComboboxList,
  ComboboxTrigger,
  ComboboxValue,
} from "@/components/ui/combobox";
import { Input } from "@/components/ui/input";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { useState } from "react";

type UserAccount = {
  id: number;
  name: string;
};

const DUMMY_ACCOUNTS: UserAccount[] = [
  {
    id: 1001,
    name: "Alice",
  },
  {
    id: 1002,
    name: "Bob",
  },
];

function formatAccount(account: UserAccount) {
  return `${account.name} · ${account.id}`;
}

const THEME_TAB_CLASS =
  "rounded text-xs font-normal text-muted shadow-none data-active:font-medium data-active:text-text data-active:shadow-none dark:data-active:border-transparent dark:data-active:bg-border dark:data-active:text-text";

export default function Header() {
  const [selectedUserAccount, setSelectedUserAccount] = useState(
    DUMMY_ACCOUNTS[0],
  );
  const [accountMenuOpen, setAccountMenuOpen] = useState(false);

  return (
    <header className="px-4 py-3 border-b border-border bg-panel flex flex-col gap-2.5">
      <div className="flex gap-2.5 items-center ">
        <h1 className="font-semibold text-base text-text">Order Desk</h1>
        <Badge
          variant="outline"
          className="h-auto py-1.5 px-3 rounded-md border border-border bg-input font-medium text-xs"
        >
          <span className="text-muted">Symbol</span>
          <span className="text-primary">AAPL</span>
        </Badge>
      </div>

      <Tabs defaultValue="system" className="w-full">
        <TabsList className="w-full rounded-md border border-border bg-input">
          <TabsTrigger value="light" className={THEME_TAB_CLASS}>
            Light
          </TabsTrigger>
          <TabsTrigger value="dark" className={THEME_TAB_CLASS}>
            Dark
          </TabsTrigger>
          <TabsTrigger value="system" className={THEME_TAB_CLASS}>
            System
          </TabsTrigger>
        </TabsList>
      </Tabs>

      <Combobox
        items={DUMMY_ACCOUNTS}
        value={selectedUserAccount}
        open={accountMenuOpen}
        onOpenChange={setAccountMenuOpen}
        onValueChange={(account) => {
          if (account) setSelectedUserAccount(account);
        }}
        itemToStringLabel={formatAccount}
        itemToStringValue={(account) => String(account.id)}
        isItemEqualToValue={(a, b) => a.id === b.id}
        filter={null}
      >
        <ComboboxTrigger
          render={
            <Button
              variant="outline"
              className="h-auto w-full justify-center gap-2 overflow-hidden rounded-md border-border! bg-input! py-1.5 px-3 text-xs font-normal shadow-none hover:bg-input! hover:text-text aria-expanded:bg-input! aria-expanded:text-text [&>svg]:hidden"
            />
          }
        >
          <span className="text-[11px] font-normal text-muted">Account</span>
          <ComboboxValue>
            {(account: UserAccount | null) => (
              <span className="text-xs font-medium text-text">
                {account ? formatAccount(account) : "Select account"}{" "}
                {accountMenuOpen ? "▴" : "▾"}
              </span>
            )}
          </ComboboxValue>
        </ComboboxTrigger>

        <ComboboxContent
          sideOffset={4}
          className="w-(--anchor-width) min-w-(--anchor-width) max-w-(--anchor-width) overflow-hidden rounded-lg border border-border bg-panel py-1 text-text shadow-[0px_8px_16px_0px_rgba(0,0,0,0.12)] ring-0"
        >
          <p className="px-3 py-1 text-[10px] font-normal text-muted">
            Switch account
          </p>
          <ComboboxList className="max-h-none p-0">
            {DUMMY_ACCOUNTS.map((account) => (
              <ComboboxItem
                key={account.id}
                value={account}
                className="rounded-none py-2 pr-3 pl-3 text-xs font-normal text-text data-highlighted:bg-[#f1f5f9]! data-highlighted:text-text data-selected:bg-[#f1f5f9]! data-selected:font-medium data-selected:text-text [&>span]:right-3 [&_svg]:size-[11px]! [&_svg]:text-primary"
              >
                {formatAccount(account)}
              </ComboboxItem>
            ))}
          </ComboboxList>
        </ComboboxContent>
      </Combobox>

      <div className="grid grid-cols-2 gap-2">
        <Badge
          variant="outline"
          className="h-auto py-1.5 px-3 rounded-md border border-border bg-input font-normal text-xs w-full"
        >
          <span className="text-muted">Available</span>
          <span className="text-primary">10,000.00</span>
        </Badge>

        <Badge
          variant="outline"
          className="h-auto py-1.5 px-3 rounded-md border border-border bg-input font-normal text-xs w-full"
        >
          <span className="text-muted">Reserved</span>
          <span className="text-primary">0.00</span>
        </Badge>
      </div>

      <div className="flex gap-2">
        <Input
          id="amount"
          type="number"
          placeholder="Amount"
          className="rounded-md border border-border bg-input text-xs"
        />
        <Button className="text-white bg-primary rounded-lg">Deposit</Button>
      </div>
    </header>
  );
}
