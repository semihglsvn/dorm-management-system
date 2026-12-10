"use client";

import { FormEvent, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { apiFetch, ApiError } from "@/lib/api";
import { getSession, saveSession } from "@/lib/auth";
import { AuthResponse, MessageResponse } from "@/lib/types";

type AuthView = "login" | "forgot" | "reset";

export default function HomeLoginPage() {
  const router = useRouter();
  const [checkingSession, setCheckingSession] = useState(true);
  const [view, setView] = useState<AuthView>("login");

  const [identifier, setIdentifier] = useState("");
  const [password, setPassword] = useState("");

  const [recoveryIdentifier, setRecoveryIdentifier] = useState("");
  const [resetCode, setResetCode] = useState("");
  const [newPassword, setNewPassword] = useState("");

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  useEffect(() => {
    const existing = getSession();
    if (existing?.token) {
      router.replace(existing.role === "STAFF" ? "/staff" : "/student");
      return;
    }
    setCheckingSession(false);
  }, [router]);

  async function handleLogin(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setSubmitting(true);

    try {
      const auth = await apiFetch<AuthResponse>("/auth/login", {
        method: "POST",
        body: JSON.stringify({ identifier: identifier.trim(), password }),
      });
      saveSession(auth);
      router.replace(auth.role === "STAFF" ? "/staff" : "/student");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Giriş yapılamadı.");
      setSubmitting(false);
    }
  }

  async function handleForgotPassword(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setSubmitting(true);

    try {
      const res = await apiFetch<MessageResponse>("/auth/forgot-password", {
        method: "POST",
        body: JSON.stringify({ identifier: recoveryIdentifier.trim() }),
      });
      setNotice(res.message);
      setView("reset");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Kod gönderilemedi.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleResetPassword(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setSubmitting(true);

    try {
      const res = await apiFetch<MessageResponse>("/auth/reset-password", {
        method: "POST",
        body: JSON.stringify({
          token: resetCode.trim().toUpperCase(),
          newPassword,
        }),
      });
      setNotice(res.message);
      setResetCode("");
      setNewPassword("");
      setView("login");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Şifre sıfırlanamadı.");
    } finally {
      setSubmitting(false);
    }
  }

  if (checkingSession) {
    return (
      <main className="gov-page">
        <div className="gov-login-wrap">
          <p style={{ fontSize: "14px", color: "#495057" }}>Oturum kontrol ediliyor...</p>
        </div>
      </main>
    );
  }

  return (
    <main className="gov-page">
      <div className="gov-login-wrap">
        <div className="gov-login-card">
          <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "12px", marginBottom: "16px" }}>
            <div style={{ fontSize: "11px", fontFamily: "monospace", textTransform: "uppercase", color: "#495057" }}>
              Yurt Yönetim Sistemi
            </div>
            <h1 style={{ margin: "4px 0 0", fontSize: "20px", fontWeight: 600 }}>
              {view === "login" && "Sistem Girişi"}
              {view === "forgot" && "Şifre Sıfırlama"}
              {view === "reset" && "Yeni Şifre Belirle"}
            </h1>
          </div>

          {error && (
            <div role="alert" className="gov-notice-error">
              {error}
            </div>
          )}

          {notice && (
            <div role="status" className="gov-notice-ok">
              {notice}
            </div>
          )}

          {view === "login" && (
            <form onSubmit={handleLogin} style={{ marginTop: "16px" }}>
              <div className="gov-field">
                <label htmlFor="identifier" className="gov-label">
                  Kullanıcı Adı, E-posta veya Numara
                </label>
                <input
                  id="identifier"
                  type="text"
                  required
                  autoComplete="username"
                  value={identifier}
                  onChange={(e) => setIdentifier(e.target.value)}
                  placeholder="Öğrenci no, personel no, e-posta veya kullanıcı adı"
                  className="gov-input"
                />
              </div>

              <div className="gov-field">
                <label htmlFor="password" className="gov-label">
                  Şifre
                </label>
                <input
                  id="password"
                  type="password"
                  required
                  autoComplete="current-password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="gov-input"
                />
              </div>

              <button type="submit" disabled={submitting} className="gov-btn-primary" style={{ width: "100%" }}>
                {submitting ? "Giriş yapılıyor..." : "Giriş Yap"}
              </button>

              <div style={{ marginTop: "14px", display: "flex", justifyContent: "space-between" }}>
                <button
                  type="button"
                  onClick={() => {
                    setError(null);
                    setNotice(null);
                    setView("forgot");
                  }}
                  className="gov-link-btn"
                >
                  Şifremi unuttum
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setError(null);
                    setNotice(null);
                    setView("reset");
                  }}
                  className="gov-link-btn"
                >
                  Kod ile sıfırla
                </button>
              </div>
            </form>
          )}

          {view === "forgot" && (
            <form onSubmit={handleForgotPassword} style={{ marginTop: "16px" }}>
              <div className="gov-field">
                <label htmlFor="recoveryIdentifier" className="gov-label">
                  E-posta veya Kullanıcı Adı
                </label>
                <input
                  id="recoveryIdentifier"
                  type="text"
                  required
                  value={recoveryIdentifier}
                  onChange={(e) => setRecoveryIdentifier(e.target.value)}
                  placeholder="Kayıtlı e-posta veya kullanıcı adı"
                  className="gov-input"
                />
              </div>

              <button type="submit" disabled={submitting} className="gov-btn-primary" style={{ width: "100%" }}>
                {submitting ? "Gönderiliyor..." : "6 Haneli Kod Gönder"}
              </button>

              <div style={{ marginTop: "14px" }}>
                <button
                  type="button"
                  onClick={() => {
                    setError(null);
                    setNotice(null);
                    setView("login");
                  }}
                  className="gov-link-btn"
                >
                  Giriş ekranına dön
                </button>
              </div>
            </form>
          )}

          {view === "reset" && (
            <form onSubmit={handleResetPassword} style={{ marginTop: "16px" }}>
              <div className="gov-field">
                <label htmlFor="resetCode" className="gov-label">
                  6 Haneli Sıfırlama Kodu
                </label>
                <input
                  id="resetCode"
                  type="text"
                  required
                  maxLength={6}
                  value={resetCode}
                  onChange={(e) => setResetCode(e.target.value.toUpperCase())}
                  placeholder="ABCDEF"
                  className="gov-input"
                  style={{ fontFamily: "monospace", letterSpacing: "0.18em" }}
                />
              </div>

              <div className="gov-field">
                <label htmlFor="newPassword" className="gov-label">
                  Yeni Şifre (en az 6 karakter)
                </label>
                <input
                  id="newPassword"
                  type="password"
                  required
                  minLength={6}
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  className="gov-input"
                />
              </div>

              <button type="submit" disabled={submitting} className="gov-btn-primary" style={{ width: "100%" }}>
                {submitting ? "Güncelleniyor..." : "Şifreyi Sıfırla"}
              </button>

              <div style={{ marginTop: "14px" }}>
                <button
                  type="button"
                  onClick={() => {
                    setError(null);
                    setNotice(null);
                    setView("login");
                  }}
                  className="gov-link-btn"
                >
                  Giriş ekranına dön
                </button>
              </div>
            </form>
          )}
        </div>
      </div>
    </main>
  );
}