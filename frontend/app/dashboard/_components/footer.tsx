export default function Footer() {
  return (
    <footer className="mt-auto py-2.75 px-4 bg-card border-t border-border sticky bottom-0">
      <div className="flex items-center justify-between">
        <p className="text-xs text-muted-foreground">16:01:00 HKT</p>

        <div className="flex items-center gap-1">
          <div className="w-2 h-2 rounded-full bg-destructive"></div>
          <p className="text-xs text-muted-foreground">Offline</p>
        </div>
      </div>
    </footer>
  );
}
