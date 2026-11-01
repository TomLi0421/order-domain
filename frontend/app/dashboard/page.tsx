import CancelOrderForm from "./_components/cancel-order/cancel-order-form";
import OpenOrder from "./_components/open-order/open-order";
import OrderBook from "./_components/order-book/order-book";
import PlaceOrderForm from "./_components/place-order/place-order-form";
import Trades from "./_components/trades/trades";

export default function DashboardPage() {
  return (
    <main className="flex flex-col gap-4 p-4">
      <PlaceOrderForm />
      <CancelOrderForm />
      <OpenOrder />
      <OrderBook />
      <Trades />
    </main>
  );
}
