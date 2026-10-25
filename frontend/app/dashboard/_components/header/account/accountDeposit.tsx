import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

export default function AccountDeposit() {
  return (
    <div className="flex gap-2">
      <Input
        id="amount"
        type="number"
        placeholder="Amount"
        className="rounded-md border border-border bg-input text-xs"
      />
      <Button className="text-white bg-primary rounded-lg">Deposit</Button>
    </div>
  );
}
