import { Suspense } from "react";
import Footer from "./_components/footer";
import Header from "./_components/header/header";

export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <div className="flex flex-col min-h-screen">
      <Suspense>
        <Header />
      </Suspense>
      {children}
      <Footer />
    </div>
  );
}
