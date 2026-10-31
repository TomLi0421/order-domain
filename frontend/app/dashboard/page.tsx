import CancelOrder from "./_components/cancel-order/cancel-order";
import PlaceOrderForm from "./_components/place-order/place-order-form";

export default function DashboardPage() {
  return (
    <main className="flex flex-col gap-4 p-4">
      <PlaceOrderForm />
      <CancelOrder />
    </main>
  );
}
