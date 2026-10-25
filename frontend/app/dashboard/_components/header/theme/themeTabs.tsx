import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";

const THEME_TAB_CLASS =
  "rounded text-xs font-normal text-muted shadow-none data-active:font-medium data-active:text-text data-active:shadow-none dark:data-active:border-transparent dark:data-active:bg-border dark:data-active:text-text";

export default function ThemeTabs() {
  return (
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
  );
}
