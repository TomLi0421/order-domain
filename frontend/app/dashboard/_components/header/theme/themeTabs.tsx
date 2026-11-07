"use client";

import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { useTheme } from "next-themes";
import { useEffect, useState } from "react";

const THEME_TAB_CLASS =
  "rounded text-xs font-normal text-muted-foreground shadow-none data-active:bg-border data-active:font-medium data-active:text-foreground data-active:shadow-none dark:data-active:border-transparent dark:data-active:bg-border dark:data-active:text-foreground";

export default function ThemeTabs() {
  const { theme, setTheme } = useTheme();
  const [isHydrated, setIsHydrated] = useState(false);

  useEffect(() => {
    const handleHydration = () => {
      setIsHydrated(true);
    };

    handleHydration();
  }, []);

  // Return a skeleton, null, or fallback layout during SSR/hydration
  if (!isHydrated) {
    return <div className="h-9 w-full bg-input rounded-md animate-pulse" />;
  }

  return (
    <Tabs
      value={theme}
      className="w-full lg:w-auto"
      onValueChange={(value) => setTheme(value)}
    >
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
  );
}
