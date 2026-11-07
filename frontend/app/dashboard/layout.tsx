import { ReactNode, Suspense } from "react";
import DashboardShell from "./DashboardShell";
import Footer from "./_components/footer";

export default function DashboardLayout({ children }: { children: ReactNode }) {
  return (
    <>
      <Suspense>
        <DashboardShell>{children}</DashboardShell>
      </Suspense>
      <Footer />
    </>
  );
}
