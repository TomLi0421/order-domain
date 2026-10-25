"use client";

import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { useTheme } from "next-themes";

const THEME_TAB_CLASS =
  "rounded text-xs font-normal text-muted-foreground shadow-none data-active:font-medium data-active:text-foreground data-active:shadow-none dark:data-active:border-transparent dark:data-active:bg-border dark:data-active:text-foreground";

export default function ThemeTabs() {
  const { setTheme } = useTheme();

  return (
    <Tabs defaultValue="system" className="w-full">
      <TabsList className="w-full rounded-md border border-border bg-input">
        <TabsTrigger
          value="light"
          className={THEME_TAB_CLASS}
          onClick={() => setTheme("light")}
        >
          Light
        </TabsTrigger>
        <TabsTrigger
          value="dark"
          className={THEME_TAB_CLASS}
          onClick={() => setTheme("dark")}
        >
          Dark
        </TabsTrigger>
        <TabsTrigger
          value="system"
          className={THEME_TAB_CLASS}
          onClick={() => setTheme("system")}
        >
          System
        </TabsTrigger>
      </TabsList>
    </Tabs>
  );
}
