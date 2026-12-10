"use client";

import { FormEvent, useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import PortalHeader from "@/components/PortalHeader";
import { apiFetch, ApiError } from "@/lib/api";
import { clearSession, getSession } from "@/lib/auth";
import {
  AuthResponse,
  LeaveRequestItem,
  LeaveStatus,
  MessageResponse,
  StudentProfile,
} from "@/lib/types";

type StudentTab = "room" | "leaves" | "profile";

function statusLabel(status: LeaveStatus): string {
  if (status === "APPROVED") return "Onaylandı";
  if (status === "REJECTED") return "Reddedildi";
  return "Beklemede";
}

function statusBadgeClass(status: LeaveStatus): string {
  if (status === "APPROVED") return "gov-badge gov-badge-approved";
  if (status === "REJECTED") return "gov-badge gov-badge-rejected";
  return "gov-badge gov-badge-pending";
}

export default function StudentPortalPage() {
  const router = useRouter();
  const [session, setSession] = useState<AuthResponse | null>(null);
  const [activeTab, setActiveTab] = useState<StudentTab>("room");

  const [profile, setProfile] = useState<StudentProfile | null>(null);
  const [leaves, setLeaves] = useState<LeaveRequestItem[]>([]);
  const [loading, setLoading] = useState(true);

  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [address, setAddress] = useState("");
  const [savingProfile, setSavingProfile] = useState(false);

  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [reason, setReason] = useState("");
  const [submittingLeave, setSubmittingLeave] = useState(false);

  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [changingPassword, setChangingPassword] = useState(false);

  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const loadStudentData = useCallback(
    async (auth: AuthResponse) => {
      setLoading(true);
      setError(null);
      try {
        const [profileData, leaveData] = await Promise.all([
          apiFetch<StudentProfile>(`/students/${auth.userId}`),
          apiFetch<LeaveRequestItem[]>("/leaves/me"),
        ]);
        setProfile(profileData);
        setEmail(profileData.email);
        setPhone(profileData.phone ?? "");
        setAddress(profileData.address ?? "");
        setLeaves(leaveData);
      } catch (err) {
        if (err instanceof ApiError && err.status === 401) {
          clearSession();
          router.replace("/");
          return;
        }
        setError(err instanceof ApiError ? err.message : "Veriler yüklenemedi.");
      } finally {
        setLoading(false);
      }
    },
    [router]
  );

  useEffect(() => {
    const auth = getSession();
    if (!auth?.token) {
      router.replace("/");
      return;
    }
    if (auth.role !== "STUDENT") {
      router.replace("/staff");
      return;
    }
    setSession(auth);
    void loadStudentData(auth);
  }, [loadStudentData, router]);

  async function handleProfileSave(e: FormEvent) {
    e.preventDefault();
    if (!session) return;
    setError(null);
    setNotice(null);
    setSavingProfile(true);
    try {
      const updated = await apiFetch<StudentProfile>(`/students/${session.userId}/profile`, {
        method: "PUT",
        body: JSON.stringify({
          email: email.trim(),
          phone: phone.trim(),
          address: address.trim(),
        }),
      });
      setProfile(updated);
      setNotice("İletişim ve profil bilgileri güncellendi.");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Profil güncellenemedi.");
    } finally {
      setSavingProfile(false);
    }
  }

  async function handleCreateLeave(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);

    if (startDate && endDate && startDate > endDate) {
      setError("Başlangıç tarihi bitiş tarihinden sonra olamaz.");
      return;
    }

    setSubmittingLeave(true);
    try {
      await apiFetch<LeaveRequestItem>("/leaves", {
        method: "POST",
        body: JSON.stringify({
          startDate,
          endDate,
          reason: reason.trim(),
        }),
      });
      setStartDate("");
      setEndDate("");
      setReason("");
      setNotice("İzin talebi oluşturuldu.");
      const updatedLeaves = await apiFetch<LeaveRequestItem[]>("/leaves/me");
      setLeaves(updatedLeaves);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "İzin talebi oluşturulamadı.");
    } finally {
      setSubmittingLeave(false);
    }
  }

  async function handlePasswordChange(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setChangingPassword(true);
    try {
      const res = await apiFetch<MessageResponse>("/auth/change-password", {
        method: "PUT",
        body: JSON.stringify({ currentPassword, newPassword }),
      });
      setCurrentPassword("");
      setNewPassword("");
      setNotice(res.message);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Şifre değiştirilemedi.");
    } finally {
      setChangingPassword(false);
    }
  }

  if (!session) return null;

  const occupiedBeds = profile?.currentRoomNumber ? 1 + (profile.roommates?.length ?? 0) : 0;
  const totalBeds = profile?.currentRoomCapacity ?? 0;

  return (
    <div className="gov-page">
      <PortalHeader session={session} title="Öğrenci Paneli" />

      <main className="gov-shell" style={{ flex: 1 }}>
        <div role="tablist" aria-label="Öğrenci Bölümleri" className="gov-tabs">
          <button
            type="button"
            role="tab"
            aria-selected={activeTab === "room"}
            onClick={() => {
              setError(null);
              setNotice(null);
              setActiveTab("room");
            }}
            className={`gov-tab ${activeTab === "room" ? "gov-tab-active" : ""}`}
          >
            Oda ve Oda Arkadaşları
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={activeTab === "leaves"}
            onClick={() => {
              setError(null);
              setNotice(null);
              setActiveTab("leaves");
            }}
            className={`gov-tab ${activeTab === "leaves" ? "gov-tab-active" : ""}`}
          >
            İzin İşlemleri ({leaves.length})
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={activeTab === "profile"}
            onClick={() => {
              setError(null);
              setNotice(null);
              setActiveTab("profile");
            }}
            className={`gov-tab ${activeTab === "profile" ? "gov-tab-active" : ""}`}
          >
            Profil ve Şifre
          </button>
        </div>

        {error && (
          <div role="alert" className="gov-notice-error" style={{ marginBottom: "16px" }}>
            {error}
          </div>
        )}
        {notice && (
          <div role="status" className="gov-notice-ok" style={{ marginBottom: "16px" }}>
            {notice}
          </div>
        )}

        {loading || !profile ? (
          <div className="gov-panel" style={{ fontSize: "14px", color: "#495057" }}>
            Bilgiler yükleniyor...
          </div>
        ) : (
          <>
            {activeTab === "room" && (
              <section className="gov-panel gov-stack">
                <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px" }}>
                  <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>
                    Oda ve Yerleştirme Bilgisi
                  </h2>
                  <p style={{ margin: "4px 0 0", fontSize: "12px", fontFamily: "monospace", color: "#495057" }}>
                    {profile.firstName} {profile.lastName} · Öğrenci No: {profile.studentNumber}
                  </p>
                </div>

                {profile.currentRoomNumber ? (
                  <>
                    <div className="gov-grid-3">
                      <div className="gov-panel-muted">
                        <div className="gov-label">Yurt / Bina</div>
                        <div style={{ fontSize: "15px", fontWeight: 600 }}>{profile.currentBuilding}</div>
                      </div>
                      <div className="gov-panel-muted">
                        <div className="gov-label">Oda Numarası ve Kapasite</div>
                        <div style={{ fontSize: "15px", fontWeight: 600, fontFamily: "monospace" }}>
                          Oda {profile.currentRoomNumber} ({occupiedBeds}/{totalBeds} Dolu)
                        </div>
                      </div>
                      <div className="gov-panel-muted">
                        <div className="gov-label">Yerleştirme Dönemi</div>
                        <div style={{ fontSize: "13px", fontFamily: "monospace" }}>
                          {profile.placementStartDate} — {profile.placementEndDate}
                        </div>
                      </div>
                    </div>

                    <div className="gov-panel-muted">
                      <div className="gov-label">Oda Yatak Durumu</div>
                      <div className="gov-beds">
                        {Array.from({ length: totalBeds }, (_, idx) => {
                          const occupied = idx < occupiedBeds;
                          return (
                            <span
                              key={idx}
                              title={occupied ? `Yatak ${idx + 1}: Dolu` : `Yatak ${idx + 1}: Boş`}
                              className={`gov-bed-slot ${occupied ? "gov-bed-occupied" : "gov-bed-free"}`}
                            >
                              {idx + 1}
                            </span>
                          );
                        })}
                      </div>
                    </div>

                    <div>
                      <h3 style={{ margin: "0 0 10px", fontSize: "14px", fontWeight: 600 }}>
                        Oda Arkadaşları ({profile.roommates.length})
                      </h3>
                      {profile.roommates.length === 0 ? (
                        <p style={{ margin: 0, fontSize: "13px", color: "#495057" }}>
                          Odanızda şu anda başka aktif öğrenci bulunmamaktadır.
                        </p>
                      ) : (
                        <div className="gov-table-wrap">
                          <table className="gov-table">
                            <thead>
                              <tr>
                                <th>Ad Soyad</th>
                                <th>Öğrenci No</th>
                                <th>E-posta</th>
                                <th>Telefon</th>
                              </tr>
                            </thead>
                            <tbody>
                              {profile.roommates.map((mate) => (
                                <tr key={mate.studentId}>
                                  <td style={{ fontWeight: 500 }}>{mate.fullName}</td>
                                  <td style={{ fontFamily: "monospace", fontSize: "12px" }}>
                                    {mate.studentNumber}
                                  </td>
                                  <td style={{ fontSize: "12px" }}>{mate.email}</td>
                                  <td style={{ fontFamily: "monospace", fontSize: "12px" }}>
                                    {mate.phone || "—"}
                                  </td>
                                </tr>
                              ))}
                            </tbody>
                          </table>
                        </div>
                      )}
                    </div>
                  </>
                ) : (
                  <div className="gov-panel-muted" style={{ fontSize: "13px", color: "#495057" }}>
                    Şu anda aktif bir oda yerleştirmeniz bulunmamaktadır. Yerleştirme için yurt
                    personeli ile iletişime geçiniz.
                  </div>
                )}
              </section>
            )}

            {activeTab === "leaves" && (
              <div className="gov-grid-2">
                <section className="gov-panel">
                  <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px", marginBottom: "14px" }}>
                    <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>Yeni İzin Talebi</h2>
                    <p style={{ margin: "4px 0 0", fontSize: "12px", color: "#495057" }}>
                      Başlangıç ve bitiş tarihleri ile izin nedenini giriniz.
                    </p>
                  </div>

                  <form onSubmit={handleCreateLeave}>
                    <div className="gov-field">
                      <label htmlFor="leaveStart" className="gov-label">Başlangıç Tarihi</label>
                      <input
                        id="leaveStart"
                        type="date"
                        required
                        value={startDate}
                        onChange={(e) => setStartDate(e.target.value)}
                        className="gov-input"
                        style={{ fontFamily: "monospace" }}
                      />
                    </div>
                    <div className="gov-field">
                      <label htmlFor="leaveEnd" className="gov-label">Bitiş Tarihi</label>
                      <input
                        id="leaveEnd"
                        type="date"
                        required
                        value={endDate}
                        onChange={(e) => setEndDate(e.target.value)}
                        className="gov-input"
                        style={{ fontFamily: "monospace" }}
                      />
                    </div>
                    <div className="gov-field">
                      <label htmlFor="leaveReason" className="gov-label">İzin Nedeni</label>
                      <textarea
                        id="leaveReason"
                        rows={3}
                        required
                        value={reason}
                        onChange={(e) => setReason(e.target.value)}
                        className="gov-input"
                      />
                    </div>
                    <button type="submit" disabled={submittingLeave} className="gov-btn-primary">
                      {submittingLeave ? "Gönderiliyor..." : "İzin Talebi Oluştur"}
                    </button>
                  </form>
                </section>

                <section className="gov-panel gov-stack">
                  <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px" }}>
                    <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>
                      İzin Taleplerim ve Geçmişi ({leaves.length})
                    </h2>
                  </div>

                  {leaves.length === 0 ? (
                    <p style={{ margin: 0, fontSize: "13px", color: "#495057" }}>
                      Henüz izin talebi bulunmuyor.
                    </p>
                  ) : (
                    <div className="gov-table-wrap">
                      <table className="gov-table">
                        <thead>
                          <tr>
                            <th>Tarih Aralığı</th>
                            <th>Neden</th>
                            <th>Durum</th>
                            <th>Personel Açıklaması</th>
                          </tr>
                        </thead>
                        <tbody>
                          {leaves.map((item) => (
                            <tr key={item.id}>
                              <td style={{ fontFamily: "monospace", fontSize: "12px", whiteSpace: "nowrap" }}>
                                {item.startDate} / {item.endDate}
                              </td>
                              <td>{item.reason}</td>
                              <td>
                                <span className={statusBadgeClass(item.status)}>
                                  {statusLabel(item.status)}
                                </span>
                              </td>
                              <td style={{ fontSize: "12px", color: "#495057" }}>
                                {item.staffComment || "—"}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </section>
              </div>
            )}

            {activeTab === "profile" && (
              <div className="gov-grid-2">
                <section className="gov-panel">
                  <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px", marginBottom: "14px" }}>
                    <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>Profil ve İletişim Bilgileri</h2>
                    <p style={{ margin: "4px 0 0", fontSize: "12px", fontFamily: "monospace", color: "#495057" }}>
                      Kullanıcı Adı: {profile.username} · Öğrenci No: {profile.studentNumber}
                    </p>
                  </div>

                  <form onSubmit={handleProfileSave}>
                    <div className="gov-field">
                      <label htmlFor="stuEmail" className="gov-label">E-posta</label>
                      <input
                        id="stuEmail"
                        type="email"
                        required
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        className="gov-input"
                      />
                    </div>
                    <div className="gov-field">
                      <label htmlFor="stuPhone" className="gov-label">Telefon</label>
                      <input
                        id="stuPhone"
                        type="text"
                        value={phone}
                        onChange={(e) => setPhone(e.target.value)}
                        className="gov-input"
                      />
                    </div>
                    <div className="gov-field">
                      <label htmlFor="stuAddress" className="gov-label">Adres</label>
                      <input
                        id="stuAddress"
                        type="text"
                        value={address}
                        onChange={(e) => setAddress(e.target.value)}
                        className="gov-input"
                      />
                    </div>
                    <button type="submit" disabled={savingProfile} className="gov-btn-primary">
                      {savingProfile ? "Kaydediliyor..." : "Profili Güncelle"}
                    </button>
                  </form>
                </section>

                <section className="gov-panel">
                  <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px", marginBottom: "14px" }}>
                    <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>Şifre Değiştir</h2>
                    <p style={{ margin: "4px 0 0", fontSize: "12px", color: "#495057" }}>
                      İlk giriş sonrasında geçici şifrenizi güncellemeniz önerilir.
                    </p>
                  </div>

                  <form onSubmit={handlePasswordChange}>
                    <div className="gov-field">
                      <label htmlFor="curPass" className="gov-label">Mevcut Şifre</label>
                      <input
                        id="curPass"
                        type="password"
                        required
                        value={currentPassword}
                        onChange={(e) => setCurrentPassword(e.target.value)}
                        className="gov-input"
                      />
                    </div>
                    <div className="gov-field">
                      <label htmlFor="newPass" className="gov-label">Yeni Şifre (en az 6 karakter)</label>
                      <input
                        id="newPass"
                        type="password"
                        required
                        minLength={6}
                        value={newPassword}
                        onChange={(e) => setNewPassword(e.target.value)}
                        className="gov-input"
                      />
                    </div>
                    <button type="submit" disabled={changingPassword} className="gov-btn-secondary">
                      {changingPassword ? "Güncelleniyor..." : "Şifreyi Güncelle"}
                    </button>
                  </form>
                </section>
              </div>
            )}
          </>
        )}
      </main>
    </div>
  );
}