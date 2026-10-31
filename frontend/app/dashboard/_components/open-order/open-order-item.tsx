export default function OpenOrderItem() {
  return (
    <div className="flex justify-between items-center bg-[#F1F5F9] py-2 px-2.5 rounded-md">
      <div className="flex gap-2">
        <span className="text-xs font-medium text-foreground">#1001</span>
        <span className="text-xs font-semibold uppercase">Ask</span>
        <span className="text-xs font-normal text-muted-foreground">
          10 @ 148.00
        </span>
      </div>

      <span className="text-xs font-medium text-primary uppercase">
        pending
      </span>
    </div>
  );
}
