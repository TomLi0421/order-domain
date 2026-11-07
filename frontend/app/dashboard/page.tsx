import CancelOrderForm from "./_components/cancel-order/cancel-order-form";
import OpenOrder from "./_components/open-order/open-order";
import OrderBook from "./_components/order-book/order-book";
import PlaceOrderForm from "./_components/place-order/place-order-form";
import Trades from "./_components/trades/trades";

export default function DashboardPage() {
  return (
    <main className="flex w-full min-w-0 flex-1 flex-col gap-4 p-4 lg:flex-row lg:items-start">
      <aside className="flex w-full shrink-0 flex-col gap-4 lg:w-100">
        <PlaceOrderForm />
        <CancelOrderForm />
        <OpenOrder />
      </aside>

      <section
        aria-label="Market"
        className="flex min-w-0 flex-1 flex-col gap-4"
      >
        <OrderBook />
        <Trades />
      </section>
    </main>
  );
}
