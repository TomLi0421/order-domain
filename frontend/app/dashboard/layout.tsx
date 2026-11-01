import { ReactNode, Suspense } from "react";
import Footer from "./_components/footer";
import Header from "./_components/header/header";
import { AccountProvider } from "@/context/AccountContext";

export default function DashboardLayout({ children }: { children: ReactNode }) {
  return (
    <AccountProvider>
      <div className="flex flex-col min-h-screen">
        <Suspense>
          <Header />
        </Suspense>
        {children}
        <Footer />
      </div>
    </AccountProvider>
  );
}
