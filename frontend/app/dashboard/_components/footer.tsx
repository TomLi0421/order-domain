export default function Footer() {
  return (
    <footer className="mt-auto py-2.75 px-4 bg-panel border-t border-border">
      <div className="flex items-center justify-between">
        <p className="text-xs text-muted">16:01:00 HKT</p>

        <div className="flex items-center gap-1">
          <div className="w-2 h-2 rounded-full bg-danger"></div>
          <p className="text-xs text-muted">Offline</p>
        </div>
      </div>
    </footer>
  );
}
