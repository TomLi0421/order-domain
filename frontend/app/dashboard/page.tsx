import CancelOrderForm from "./_components/cancel-order/cancel-order-form";
import OpenOrder from "./_components/open-order/open-order";
import OrderBook from "./_components/order-book/order-book";
import PlaceOrderForm from "./_components/place-order/place-order-form";
import TradeHistory from "./_components/trade-history/trade-history";

export default function DashboardPage() {
  return (
    <main className="flex flex-col gap-4 p-4">
      <PlaceOrderForm />
      <CancelOrderForm />
      <OpenOrder />
      <OrderBook />
      <TradeHistory />
    </main>
  );
}
