"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import Navbar from "@/components/PortalHeader";
import { apiRequest, ApiClientError } from "@/lib/api";
import { saveAuth } from "@/lib/auth";
import { AuthResponse, Role } from "@/lib/types";

export default function RegisterPage() {
  const router = useRouter();
  const [role, setRole] = useState<Role>("STUDENT");
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [password, setPassword] = useState("");
  const [studentNumber, setStudentNumber] = useState("");
  const [address, setAddress] = useState("");
  const [staffNumber, setStaffNumber] = useState("");
  const [title, setTitle] = useState("");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const auth = await apiRequest<AuthResponse>("/auth/register", {
        method: "POST",
        body: JSON.stringify({
          role,
          firstName,
          lastName,
          username,
          email,
          phone: phone.trim() || null,
          password,
          studentNumber: role === "STUDENT" ? studentNumber.trim() : null,
          address: role === "STUDENT" ? address.trim() || null : null,
          staffNumber: role === "STAFF" ? staffNumber.trim() : null,
          title: role === "STAFF" ? title.trim() || null : null,
        }),
      });
      saveAuth(auth);
      router.push(auth.role === "STAFF" ? "/staff" : "/student");
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Kayıt sırasında hata oluştu.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <Navbar />

      <main className="flex-1 yurt-container py-8 sm:py-12 flex items-center justify-center">
        <div className="w-full max-w-lg yurt-card p-6 sm:p-8">
          <p className="text-xs font-semibold uppercase tracking-wider text-[#1c4a39]">
            Yeni Kayıt
          </p>
          <h1 className="mt-1 text-2xl font-semibold text-[#1c1917]">Hesap Oluştur</h1>
          <p className="mt-1 text-sm text-[#57534e]">
            Öğrenci veya yurt personeli hesabı açın.
          </p>

          {error && (
            <div role="alert" className="mt-4 yurt-alert-error">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-5 space-y-4">
            <div>
              <label htmlFor="role" className="yurt-label">
                Kullanıcı Rolü
              </label>
              <select
                id="role"
                value={role}
                onChange={(e) => setRole(e.target.value as Role)}
                className="yurt-input"
              >
                <option value="STUDENT">Öğrenci</option>
                <option value="STAFF">Yurt Personeli</option>
              </select>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label htmlFor="firstName" className="yurt-label">Ad</label>
                <input
                  id="firstName"
                  type="text"
                  required
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  className="yurt-input"
                />
              </div>

              <div>
                <label htmlFor="lastName" className="yurt-label">Soyad</label>
                <input
                  id="lastName"
                  type="text"
                  required
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  className="yurt-input"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label htmlFor="username" className="yurt-label">Kullanıcı Adı</label>
                <input
                  id="username"
                  type="text"
                  required
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="yurt-input"
                />
              </div>

              <div>
                <label htmlFor="phone" className="yurt-label">Telefon</label>
                <input
                  id="phone"
                  type="tel"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  placeholder="0555..."
                  className="yurt-input"
                />
              </div>
            </div>

            <div>
              <label htmlFor="email" className="yurt-label">E-posta</label>
              <input
                id="email"
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="yurt-input"
              />
            </div>

            <div>
              <label htmlFor="regPassword" className="yurt-label">Şifre (en az 6 karakter)</label>
              <input
                id="regPassword"
                type="password"
                required
                minLength={6}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="yurt-input"
              />
            </div>

            {role === "STUDENT" ? (
              <>
                <div>
                  <label htmlFor="studentNumber" className="yurt-label">Öğrenci Numarası</label>
                  <input
                    id="studentNumber"
                    type="text"
                    required
                    value={studentNumber}
                    onChange={(e) => setStudentNumber(e.target.value)}
                    className="yurt-input font-mono"
                  />
                </div>

                <div>
                  <label htmlFor="address" className="yurt-label">Adres</label>
                  <input
                    id="address"
                    type="text"
                    value={address}
                    onChange={(e) => setAddress(e.target.value)}
                    className="yurt-input"
                  />
                </div>
              </>
            ) : (
              <>
                <div>
                  <label htmlFor="staffNumber" className="yurt-label">Personel Numarası</label>
                  <input
                    id="staffNumber"
                    type="text"
                    required
                    value={staffNumber}
                    onChange={(e) => setStaffNumber(e.target.value)}
                    className="yurt-input font-mono"
                  />
                </div>

                <div>
                  <label htmlFor="title" className="yurt-label">Görev / Ünvan</label>
                  <input
                    id="title"
                    type="text"
                    value={title}
                    onChange={(e) => setTitle(e.target.value)}
                    placeholder="ör. Yurt Müdürü / Belletmen"
                    className="yurt-input"
                  />
                </div>
              </>
            )}

            <button type="submit" disabled={loading} className="yurt-btn-primary w-full mt-2">
              {loading ? "Kayıt oluşturuluyor..." : "Kayıt Ol"}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-[#57534e]">
            Zaten hesabınız var mı?{" "}
            <Link href="/login" className="font-medium text-[#1c4a39] underline underline-offset-2">
              Giriş Yap
            </Link>
          </p>
        </div>
      </main>
    </>
  );
}