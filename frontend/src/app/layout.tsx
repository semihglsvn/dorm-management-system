import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Yurt Yönetim Sistemi",
  description: "Yurt Yönetim, Yerleştirme ve İzin Sistemi",
  robots: {
    index: false,
    follow: false,
    nocache: true,
    googleBot: {
      index: false,
      follow: false,
      noimageindex: true,
    },
  },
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