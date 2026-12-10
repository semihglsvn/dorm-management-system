"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import Navbar from "@/components/PortalHeader";
import { apiRequest, ApiClientError } from "@/lib/api";
import { saveAuth } from "@/lib/auth";
import { AuthResponse } from "@/lib/types";

export default function LoginPage() {
  const router = useRouter();
  const [identifier, setIdentifier] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const auth = await apiRequest<AuthResponse>("/auth/login", {
        method: "POST",
        body: JSON.stringify({ identifier, password }),
      });
      saveAuth(auth);
      router.push(auth.role === "STAFF" ? "/staff" : "/student");
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Giriş sırasında hata oluştu.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <Navbar />

      <main className="flex-1 yurt-container py-8 sm:py-12 flex items-center justify-center">
        <div className="w-full max-w-md yurt-card p-6 sm:p-8">
          <p className="text-xs font-semibold uppercase tracking-wider text-[#1c4a39]">
            Kimlik Doğrulama
          </p>
          <h1 className="mt-1 text-2xl font-semibold text-[#1c1917]">Giriş Yap</h1>
          <p className="mt-1 text-sm text-[#57534e]">
            Kullanıcı adı, e-posta veya öğrenci/personel numaranızla devam edin.
          </p>

          {error && (
            <div role="alert" className="mt-4 yurt-alert-error">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-5 space-y-4">
            <div>
              <label htmlFor="identifier" className="yurt-label">
                Kullanıcı Adı, E-posta veya Numara
              </label>
              <input
                id="identifier"
                type="text"
                required
                autoComplete="username"
                value={identifier}
                onChange={(e) => setIdentifier(e.target.value)}
                placeholder="ör. 20240001 veya staff1"
                className="yurt-input"
              />
            </div>

            <div>
              <label htmlFor="password" className="yurt-label">
                Şifre
              </label>
              <input
                id="password"
                type="password"
                required
                autoComplete="current-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="yurt-input"
              />
            </div>

            <button type="submit" disabled={loading} className="yurt-btn-primary w-full">
              {loading ? "Giriş yapılıyor..." : "Giriş Yap"}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-[#57534e]">
            Hesabınız yok mu?{" "}
            <Link href="/register" className="font-medium text-[#1c4a39] underline underline-offset-2">
              Kayıt Ol
            </Link>
          </p>
        </div>
      </main>
    </>
  );
}