import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Yurt Yönetim Sistemi",
  description: "Yurt Yönetim, Yerleştirme ve İzin Sistemi",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="tr">
      <body>{children}</body>
    </html>
  );
}