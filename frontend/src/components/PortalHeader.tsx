"use client";

import { useRouter } from "next/navigation";
import { clearSession } from "@/lib/auth";
import { AuthResponse } from "@/lib/types";

interface PortalHeaderProps {
  session: AuthResponse;
  title: string;
}

export default function PortalHeader({ session, title }: PortalHeaderProps) {
  const router = useRouter();

  function handleLogout() {
    clearSession();
    router.replace("/");
  }

  return (
    <header className="bg-white border-b border-[#ced4da]">
      <div className="gov-shell py-3.5 flex flex-wrap items-center justify-between gap-3">
        <div className="min-w-0">
          <p className="font-mono text-[11px] uppercase tracking-wider text-[#495057]">
            Yurt Yönetim Sistemi · {session.role}
          </p>
          <h1 className="text-base sm:text-lg font-semibold text-[#1f2428] truncate">
            {title}
          </h1>
        </div>

        <div className="flex items-center gap-3">
          <div className="text-right hidden sm:block">
            <p className="text-sm font-medium text-[#1f2428]">{session.displayName}</p>
            <p className="text-xs font-mono text-[#495057]">{session.username}</p>
          </div>
          <button type="button" onClick={handleLogout} className="gov-btn-secondary">
            Çıkış Yap
          </button>
        </div>
      </div>
    </header>
  );
}