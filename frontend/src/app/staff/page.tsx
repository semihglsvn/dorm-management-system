"use client";

import { FormEvent, useCallback, useEffect, useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import LeaveCalendar from "@/components/LeaveCalendar";
import PortalHeader from "@/components/PortalHeader";
import RoomBedMap from "@/components/RoomBedMap";
import { apiFetch, ApiError } from "@/lib/api";
import { clearSession, getSession } from "@/lib/auth";
import {
  AuthResponse,
  DormRoom,
  LeaveRequestItem,
  LeaveStatus,
  RoomPlacement,
  StudentCreatedResponse,
  StudentProfile,
} from "@/lib/types";

type StaffTab = "rooms" | "students" | "placements" | "leaves";
type LeaveFilter = "ALL" | LeaveStatus;

function statusText(status: LeaveStatus): string {
  if (status === "APPROVED") return "Onaylandı";
  if (status === "REJECTED") return "Reddedildi";
  return "Beklemede";
}

function statusBadgeClass(status: LeaveStatus): string {
  if (status === "APPROVED") return "gov-badge gov-badge-approved";
  if (status === "REJECTED") return "gov-badge gov-badge-rejected";
  return "gov-badge gov-badge-pending";
}

export default function StaffPortalPage() {
  const router = useRouter();
  const [session, setSession] = useState<AuthResponse | null>(null);
  const [activeTab, setActiveTab] = useState<StaffTab>("rooms");

  const [students, setStudents] = useState<StudentProfile[]>([]);
  const [rooms, setRooms] = useState<DormRoom[]>([]);
  const [allLeaves, setAllLeaves] = useState<LeaveRequestItem[]>([]);
  const [onLeaveList, setOnLeaveList] = useState<LeaveRequestItem[]>([]);

  const [studentQuery, setStudentQuery] = useState("");
  const [selectedStudent, setSelectedStudent] = useState<StudentProfile | null>(null);
  const [selectedStudentLeaves, setSelectedStudentLeaves] = useState<LeaveRequestItem[]>([]);

  const [selectedRoom, setSelectedRoom] = useState<DormRoom | null>(null);
  const [roomActivePlacements, setRoomActivePlacements] = useState<RoomPlacement[]>([]);

  // Create student form
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [studentNumber, setStudentNumber] = useState("");
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [address, setAddress] = useState("");
  const [creatingStudent, setCreatingStudent] = useState(false);

  // Create/Edit room form
  const [editingRoomId, setEditingRoomId] = useState<number | null>(null);
  const [buildingName, setBuildingName] = useState("");
  const [roomNumber, setRoomNumber] = useState("");
  const [capacity, setCapacity] = useState("2");
  const [features, setFeatures] = useState("");
  const [savingRoom, setSavingRoom] = useState(false);
  const [deletingRoom, setDeletingRoom] = useState(false);
  const [confirmDeleteRoomId, setConfirmDeleteRoomId] = useState<number | null>(null);

  // Placement form
  const [placementStudentId, setPlacementStudentId] = useState("");
  const [placementRoomId, setPlacementRoomId] = useState("");
  const [placementStart, setPlacementStart] = useState("");
  const [placementEnd, setPlacementEnd] = useState("");
  const [placementMode, setPlacementMode] = useState<"assign" | "transfer">("assign");
  const [savingPlacement, setSavingPlacement] = useState(false);

  // Leave review & calendar filters
  const [leaveFilter, setLeaveFilter] = useState<LeaveFilter>("ALL");
  const [calendarSelectedDate, setCalendarSelectedDate] = useState<string | null>(null);
  const [reviewComments, setReviewComments] = useState<Record<number, string>>({});
  const [rangeStart, setRangeStart] = useState("");
  const [rangeEnd, setRangeEnd] = useState("");

  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const pendingCount = useMemo(
    () => allLeaves.filter((lv) => lv.status === "PENDING").length,
    [allLeaves]
  );

  const filteredLeaves = useMemo(() => {
    return allLeaves.filter((lv) => {
      if (leaveFilter !== "ALL" && lv.status !== leaveFilter) {
        return false;
      }
      if (calendarSelectedDate) {
        return lv.startDate <= calendarSelectedDate && lv.endDate >= calendarSelectedDate;
      }
      return true;
    });
  }, [allLeaves, calendarSelectedDate, leaveFilter]);

  const refreshAll = useCallback(
    async (queryText = "") => {
      const q = queryText.trim();
      const studentPath = q ? `/students?query=${encodeURIComponent(q)}` : "/students";
      const [stuList, roomList, leaveList] = await Promise.all([
        apiFetch<StudentProfile[]>(studentPath),
        apiFetch<DormRoom[]>("/rooms"),
        apiFetch<LeaveRequestItem[]>("/leaves"),
      ]);
      setStudents(stuList);
      setRooms(roomList);
      setAllLeaves(leaveList);
      if (!placementStudentId && stuList.length > 0) {
        setPlacementStudentId(String(stuList[0].id));
      }
      if (!placementRoomId && roomList.length > 0) {
        setPlacementRoomId(String(roomList[0].id));
      }
    },
    [placementRoomId, placementStudentId]
  );

  useEffect(() => {
    const auth = getSession();
    if (!auth?.token) {
      router.replace("/");
      return;
    }
    if (auth.role !== "STAFF") {
      router.replace("/student");
      return;
    }
    setSession(auth);
    void refreshAll().catch((err) => {
      if (err instanceof ApiError && err.status === 401) {
        clearSession();
        router.replace("/");
        return;
      }
      setError(err instanceof ApiError ? err.message : "Veriler yüklenemedi.");
    });
  }, [refreshAll, router]);

  async function handleSelectRoom(room: DormRoom) {
    setSelectedRoom(room);
    setEditingRoomId(room.id);
    setConfirmDeleteRoomId(null);
    setBuildingName(room.buildingName);
    setRoomNumber(room.roomNumber);
    setCapacity(String(room.capacity));
    setFeatures(room.features ?? "");
    try {
      const activeList = await apiFetch<RoomPlacement[]>(`/placements/room/${room.id}/active`);
      setRoomActivePlacements(activeList);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Oda yerleşimleri alınamadı.");
    }
  }

  function resetRoomForm() {
    setEditingRoomId(null);
    setConfirmDeleteRoomId(null);
    setBuildingName("");
    setRoomNumber("");
    setCapacity("2");
    setFeatures("");
  }

  async function handleDeleteRoom(roomId: number) {
    setError(null);
    setNotice(null);
    setDeletingRoom(true);
    try {
      await apiFetch<void>(`/rooms/${roomId}`, {
        method: "DELETE",
      });
      if (placementRoomId === String(roomId)) {
        setPlacementRoomId("");
      }
      setSelectedRoom(null);
      setRoomActivePlacements([]);
      resetRoomForm();
      setNotice("Oda silindi.");
      await refreshAll(studentQuery);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Oda silinemedi.");
    } finally {
      setDeletingRoom(false);
      setConfirmDeleteRoomId(null);
    }
  }

  async function handleRoomSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setSavingRoom(true);
    try {
      const payload = {
        buildingName: buildingName.trim(),
        roomNumber: roomNumber.trim(),
        capacity: Number(capacity),
        features: features.trim() || null,
      };
      if (editingRoomId) {
        await apiFetch<DormRoom>(`/rooms/${editingRoomId}`, {
          method: "PUT",
          body: JSON.stringify(payload),
        });
        setNotice("Oda bilgileri güncellendi.");
      } else {
        await apiFetch<DormRoom>("/rooms", {
          method: "POST",
          body: JSON.stringify(payload),
        });
        setNotice("Yeni oda oluşturuldu.");
      }
      resetRoomForm();
      await refreshAll(studentQuery);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Oda işlemi başarısız.");
    } finally {
      setSavingRoom(false);
    }
  }

  async function handleCreateStudent(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setCreatingStudent(true);
    try {
      const created = await apiFetch<StudentCreatedResponse>("/students", {
        method: "POST",
        body: JSON.stringify({
          firstName: firstName.trim(),
          lastName: lastName.trim(),
          studentNumber: studentNumber.trim(),
          username: username.trim(),
          email: email.trim(),
          phone: phone.trim() || null,
          address: address.trim() || null,
        }),
      });
      setFirstName("");
      setLastName("");
      setStudentNumber("");
      setUsername("");
      setEmail("");
      setPhone("");
      setAddress("");
      setNotice(
        created.emailSent
          ? `Öğrenci hesabı oluşturuldu (${created.student.studentNumber}) ve giriş bilgileri e-posta ile gönderildi.`
          : `Öğrenci hesabı oluşturuldu (${created.student.studentNumber}).`
      );
      await refreshAll(studentQuery);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Öğrenci kaydı oluşturulamadı.");
    } finally {
      setCreatingStudent(false);
    }
  }

  async function handleInspectStudent(student: StudentProfile) {
    setSelectedStudent(student);
    try {
      const history = await apiFetch<LeaveRequestItem[]>(`/leaves/student/${student.id}`);
      setSelectedStudentLeaves(history);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Öğrenci izin geçmişi alınamadı.");
    }
  }

  async function handlePlacementSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setSavingPlacement(true);
    try {
      const endpoint = placementMode === "transfer" ? "/placements/transfer" : "/placements";
      await apiFetch<RoomPlacement>(endpoint, {
        method: "POST",
        body: JSON.stringify({
          studentId: Number(placementStudentId),
          roomId: Number(placementRoomId),
          startDate: placementStart,
          endDate: placementEnd,
        }),
      });
      setNotice(placementMode === "transfer" ? "Oda değişikliği tamamlandı." : "Öğrenci odaya yerleştirildi.");
      await refreshAll(studentQuery);
      if (selectedRoom) {
        const updatedActive = await apiFetch<RoomPlacement[]>(
          `/placements/room/${selectedRoom.id}/active`
        );
        setRoomActivePlacements(updatedActive);
      }
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Yerleştirme işlemi başarısız.");
    } finally {
      setSavingPlacement(false);
    }
  }

  async function handleDeactivatePlacement(placementId: number) {
    setError(null);
    setNotice(null);
    try {
      await apiFetch<RoomPlacement>(`/placements/${placementId}/deactivate`, {
        method: "PATCH",
      });
      setNotice("Yerleştirme kaydı pasifleştirildi.");
      await refreshAll(studentQuery);
      if (selectedRoom) {
        const updatedActive = await apiFetch<RoomPlacement[]>(
          `/placements/room/${selectedRoom.id}/active`
        );
        setRoomActivePlacements(updatedActive);
      }
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Pasifleştirme başarısız.");
    }
  }

  async function handleReviewLeave(leaveId: number, action: "approve" | "reject") {
    setError(null);
    setNotice(null);
    try {
      const comment = reviewComments[leaveId]?.trim() || null;
      await apiFetch<LeaveRequestItem>(`/leaves/${leaveId}/${action}`, {
        method: "PATCH",
        body: JSON.stringify({ comment }),
      });
      setNotice(action === "approve" ? "İzin talebi onaylandı." : "İzin talebi reddedildi.");
      await refreshAll(studentQuery);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "İzin kararı kaydedilemedi.");
    }
  }

  async function handleOnLeaveQuery(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const list = await apiFetch<LeaveRequestItem[]>(
        `/leaves/on-leave?startDate=${encodeURIComponent(rangeStart)}&endDate=${encodeURIComponent(rangeEnd)}`
      );
      setOnLeaveList(list);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Tarih aralığı sorgulanamadı.");
    }
  }

  if (!session) return null;

  return (
    <div className="gov-page">
      <PortalHeader session={session} title="Personel Yönetim Paneli" />

      <main className="gov-shell" style={{ flex: 1 }}>
        <div role="tablist" aria-label="Personel Bölümleri" className="gov-tabs">
          <button
            type="button"
            role="tab"
            aria-selected={activeTab === "rooms"}
            onClick={() => {
              setError(null);
              setNotice(null);
              setActiveTab("rooms");
            }}
            className={`gov-tab ${activeTab === "rooms" ? "gov-tab-active" : ""}`}
          >
            Odalar ve Yataklar ({rooms.length})
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={activeTab === "students"}
            onClick={() => {
              setError(null);
              setNotice(null);
              setActiveTab("students");
            }}
            className={`gov-tab ${activeTab === "students" ? "gov-tab-active" : ""}`}
          >
            Öğrenci İşlemleri ({students.length})
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={activeTab === "placements"}
            onClick={() => {
              setError(null);
              setNotice(null);
              setActiveTab("placements");
            }}
            className={`gov-tab ${activeTab === "placements" ? "gov-tab-active" : ""}`}
          >
            Oda Yerleştirme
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
            İzin Yönetimi ({allLeaves.length} Talep · {pendingCount} Bekleyen)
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

        {activeTab === "rooms" && (
          <section className="gov-panel gov-stack">
            <div className="gov-row" style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "12px" }}>
              <div>
                <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>Odalar ve Yatak Yerleşimi</h2>
                <p style={{ margin: "4px 0 0", fontSize: "12px", color: "#495057" }}>
                  Oda kartına tıklayarak aktif kalanları görün veya oda bilgilerini düzenleyin.
                </p>
              </div>
              <button type="button" onClick={resetRoomForm} className="gov-btn-secondary">
                Yeni Oda Formu
              </button>
            </div>

            <RoomBedMap
              rooms={rooms}
              selectedRoomId={selectedRoom?.id ?? null}
              onSelectRoom={(r) => void handleSelectRoom(r)}
            />

            <div className="gov-grid-2">
              <form onSubmit={handleRoomSubmit} className="gov-panel-muted">
                <h3 style={{ margin: "0 0 12px", fontSize: "14px", fontWeight: 600 }}>
                  {editingRoomId ? `Oda Düzenle (#${editingRoomId})` : "Yeni Oda Ekle"}
                </h3>

                <div className="gov-grid-3">
                  <div className="gov-field">
                    <label htmlFor="bName" className="gov-label">Bina</label>
                    <input
                      id="bName"
                      type="text"
                      required
                      value={buildingName}
                      onChange={(e) => setBuildingName(e.target.value)}
                      placeholder="A Blok"
                      className="gov-input"
                    />
                  </div>
                  <div className="gov-field">
                    <label htmlFor="rNo" className="gov-label">Oda No</label>
                    <input
                      id="rNo"
                      type="text"
                      required
                      value={roomNumber}
                      onChange={(e) => setRoomNumber(e.target.value)}
                      placeholder="101"
                      className="gov-input"
                      style={{ fontFamily: "monospace" }}
                    />
                  </div>
                  <div className="gov-field">
                    <label htmlFor="rCap" className="gov-label">Kapasite</label>
                    <input
                      id="rCap"
                      type="number"
                      min={1}
                      required
                      value={capacity}
                      onChange={(e) => setCapacity(e.target.value)}
                      className="gov-input"
                      style={{ fontFamily: "monospace" }}
                    />
                  </div>
                </div>

                <div className="gov-field">
                  <label htmlFor="rFeat" className="gov-label">Özellikler</label>
                  <input
                    id="rFeat"
                    type="text"
                    value={features}
                    onChange={(e) => setFeatures(e.target.value)}
                    placeholder="Çalışma masası, banyo, balkon"
                    className="gov-input"
                  />
                </div>

                <div style={{ display: "flex", flexWrap: "wrap", gap: "8px", alignItems: "center" }}>
                  <button type="submit" disabled={savingRoom || deletingRoom} className="gov-btn-primary">
                    {savingRoom ? "Kaydediliyor..." : editingRoomId ? "Odayı Güncelle" : "Oda Oluştur"}
                  </button>

                  {editingRoomId !== null && (
                    confirmDeleteRoomId === editingRoomId ? (
                      <>
                        <button
                          type="button"
                          disabled={deletingRoom || savingRoom}
                          onClick={() => void handleDeleteRoom(editingRoomId)}
                          className="gov-btn-danger"
                        >
                          {deletingRoom ? "Siliniyor..." : "Silmeyi Onayla"}
                        </button>
                        <button
                          type="button"
                          disabled={deletingRoom}
                          onClick={() => setConfirmDeleteRoomId(null)}
                          className="gov-btn-secondary"
                        >
                          İptal
                        </button>
                      </>
                    ) : (
                      <button
                        type="button"
                        disabled={savingRoom || deletingRoom || (selectedRoom?.activeOccupants ?? 0) > 0}
                        title={
                          (selectedRoom?.activeOccupants ?? 0) > 0
                            ? "Aktif öğrencisi bulunan oda silinemez."
                            : "Seçili odayı sil"
                        }
                        onClick={() => setConfirmDeleteRoomId(editingRoomId)}
                        className="gov-btn-danger"
                      >
                        Odayı Sil
                      </button>
                    )
                  )}
                </div>
              </form>

              <div className="gov-panel-muted">
                <h3 style={{ margin: "0 0 10px", fontSize: "14px", fontWeight: 600 }}>
                  {selectedRoom
                    ? `Seçili Oda: ${selectedRoom.buildingName} · ${selectedRoom.roomNumber}`
                    : "Seçili Oda Detayı"}
                </h3>
                {selectedRoom ? (
                  roomActivePlacements.length === 0 ? (
                    <p style={{ margin: 0, fontSize: "13px", color: "#495057" }}>
                      Bu odada aktif yerleştirme bulunmuyor.
                    </p>
                  ) : (
                    <div className="gov-table-wrap">
                      <table className="gov-table">
                        <thead>
                          <tr>
                            <th>Öğrenci</th>
                            <th>Dönem</th>
                            <th>İşlem</th>
                          </tr>
                        </thead>
                        <tbody>
                          {roomActivePlacements.map((p) => (
                            <tr key={p.id}>
                              <td>
                                <div style={{ fontWeight: 500 }}>{p.studentName}</div>
                                <div style={{ fontFamily: "monospace", fontSize: "11px", color: "#495057" }}>
                                  {p.studentNumber}
                                </div>
                              </td>
                              <td style={{ fontFamily: "monospace", fontSize: "11px" }}>
                                {p.startDate} / {p.endDate}
                              </td>
                              <td>
                                <button
                                  type="button"
                                  onClick={() => void handleDeactivatePlacement(p.id)}
                                  className="gov-btn-danger"
                                >
                                  Çıkış Yap
                                </button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )
                ) : (
                  <p style={{ margin: 0, fontSize: "13px", color: "#495057" }}>
                    Yatak doluluğunu ve kalan öğrencileri görmek için bir oda kartına tıklayın.
                  </p>
                )}
              </div>
            </div>
          </section>
        )}

        {activeTab === "students" && (
          <div className="gov-stack">
            <section className="gov-panel">
              <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px", marginBottom: "14px" }}>
                <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>Yeni Öğrenci Kaydı Oluştur</h2>
                <p style={{ margin: "4px 0 0", fontSize: "12px", color: "#495057" }}>
                  Geçici şifre üretilir ve öğrenci e-posta adresine gönderilir.
                </p>
              </div>

              <form onSubmit={handleCreateStudent}>
                <div className="gov-grid-3">
                  <div className="gov-field">
                    <label htmlFor="sFirst" className="gov-label">Ad</label>
                    <input
                      id="sFirst"
                      type="text"
                      required
                      value={firstName}
                      onChange={(e) => setFirstName(e.target.value)}
                      className="gov-input"
                    />
                  </div>
                  <div className="gov-field">
                    <label htmlFor="sLast" className="gov-label">Soyad</label>
                    <input
                      id="sLast"
                      type="text"
                      required
                      value={lastName}
                      onChange={(e) => setLastName(e.target.value)}
                      className="gov-input"
                    />
                  </div>
                  <div className="gov-field">
                    <label htmlFor="sNo" className="gov-label">Öğrenci No</label>
                    <input
                      id="sNo"
                      type="text"
                      required
                      value={studentNumber}
                      onChange={(e) => setStudentNumber(e.target.value)}
                      className="gov-input"
                      style={{ fontFamily: "monospace" }}
                    />
                  </div>
                </div>

                <div className="gov-grid-3">
                  <div className="gov-field">
                    <label htmlFor="sUser" className="gov-label">Kullanıcı Adı</label>
                    <input
                      id="sUser"
                      type="text"
                      required
                      value={username}
                      onChange={(e) => setUsername(e.target.value)}
                      className="gov-input"
                    />
                  </div>
                  <div className="gov-field">
                    <label htmlFor="sEmail" className="gov-label">E-posta</label>
                    <input
                      id="sEmail"
                      type="email"
                      required
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      className="gov-input"
                    />
                  </div>
                  <div className="gov-field">
                    <label htmlFor="sPhone" className="gov-label">Telefon</label>
                    <input
                      id="sPhone"
                      type="text"
                      value={phone}
                      onChange={(e) => setPhone(e.target.value)}
                      className="gov-input"
                    />
                  </div>
                </div>

                <div className="gov-field">
                  <label htmlFor="sAddr" className="gov-label">Adres</label>
                  <input
                    id="sAddr"
                    type="text"
                    value={address}
                    onChange={(e) => setAddress(e.target.value)}
                    className="gov-input"
                  />
                </div>

                <button type="submit" disabled={creatingStudent} className="gov-btn-primary">
                  {creatingStudent ? "Oluşturuluyor..." : "Öğrenci Hesabı Aç"}
                </button>
              </form>
            </section>

            <section className="gov-panel gov-stack">
              <div className="gov-row" style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px" }}>
                <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>Öğrenci Listesi ve Arama</h2>
                <form
                  onSubmit={(e) => {
                    e.preventDefault();
                    void refreshAll(studentQuery);
                  }}
                  style={{ display: "flex", gap: "8px", flexWrap: "wrap" }}
                >
                  <input
                    type="text"
                    value={studentQuery}
                    onChange={(e) => setStudentQuery(e.target.value)}
                    placeholder="Ad, soyad, no veya oda no"
                    className="gov-input"
                    style={{ width: "240px" }}
                  />
                  <button type="submit" className="gov-btn-secondary">Ara</button>
                </form>
              </div>

              <div className="gov-table-wrap">
                <table className="gov-table">
                  <thead>
                    <tr>
                      <th>No</th>
                      <th>Ad Soyad</th>
                      <th>Oda</th>
                      <th>İletişim</th>
                      <th>Detay</th>
                    </tr>
                  </thead>
                  <tbody>
                    {students.map((stu) => (
                      <tr key={stu.id}>
                        <td style={{ fontFamily: "monospace", fontSize: "12px" }}>{stu.studentNumber}</td>
                        <td style={{ fontWeight: 500 }}>
                          {stu.firstName} {stu.lastName}
                        </td>
                        <td style={{ fontFamily: "monospace", fontSize: "12px" }}>
                          {stu.currentRoomNumber
                            ? `${stu.currentBuilding} · ${stu.currentRoomNumber}`
                            : "Yerleştirilmemiş"}
                        </td>
                        <td style={{ fontSize: "12px" }}>
                          <div>{stu.email}</div>
                          {stu.phone && <div style={{ color: "#495057" }}>{stu.phone}</div>}
                        </td>
                        <td>
                          <button
                            type="button"
                            onClick={() => void handleInspectStudent(stu)}
                            className="gov-btn-secondary"
                          >
                            İncele
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {selectedStudent && (
                <div className="gov-panel-muted">
                  <div className="gov-row" style={{ marginBottom: "8px" }}>
                    <h3 style={{ margin: 0, fontSize: "14px", fontWeight: 600 }}>
                      Öğrenci Detayı: {selectedStudent.firstName} {selectedStudent.lastName} (
                      {selectedStudent.studentNumber})
                    </h3>
                    <button
                      type="button"
                      onClick={() => setSelectedStudent(null)}
                      className="gov-link-btn"
                    >
                      Kapat
                    </button>
                  </div>
                  <p style={{ margin: "0 0 10px", fontSize: "12px", color: "#495057" }}>
                    E-posta: {selectedStudent.email} · Telefon: {selectedStudent.phone || "—"} · Adres:{" "}
                    {selectedStudent.address || "—"}
                  </p>
                  <div style={{ fontSize: "11px", fontWeight: 600, textTransform: "uppercase", marginBottom: "6px" }}>
                    İzin Geçmişi
                  </div>
                  {selectedStudentLeaves.length === 0 ? (
                    <p style={{ margin: 0, fontSize: "12px", color: "#495057" }}>Kayıtlı izin talebi yok.</p>
                  ) : (
                    <ul style={{ margin: 0, paddingLeft: "18px", fontSize: "12px", fontFamily: "monospace" }}>
                      {selectedStudentLeaves.map((lv) => (
                        <li key={lv.id}>
                          {lv.startDate} .. {lv.endDate} [{statusText(lv.status)}] — {lv.reason}
                          {lv.staffComment ? ` (Not: ${lv.staffComment})` : ""}
                        </li>
                      ))}
                    </ul>
                  )}
                </div>
              )}
            </section>
          </div>
        )}

        {activeTab === "placements" && (
          <section className="gov-panel" style={{ maxWidth: "680px" }}>
            <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px", marginBottom: "14px" }}>
              <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>Oda Yerleştirme / Değişikliği</h2>
            </div>

            <form onSubmit={handlePlacementSubmit}>
              <div className="gov-field">
                <label htmlFor="pMode" className="gov-label">İşlem Türü</label>
                <select
                  id="pMode"
                  value={placementMode}
                  onChange={(e) => setPlacementMode(e.target.value as "assign" | "transfer")}
                  className="gov-input"
                >
                  <option value="assign">Yeni Yerleştirme</option>
                  <option value="transfer">Oda Değişikliği (Transfer)</option>
                </select>
              </div>

              <div className="gov-grid-2">
                <div className="gov-field">
                  <label htmlFor="pStudent" className="gov-label">Öğrenci</label>
                  <select
                    id="pStudent"
                    required
                    value={placementStudentId}
                    onChange={(e) => setPlacementStudentId(e.target.value)}
                    className="gov-input"
                  >
                    {students.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.studentNumber} — {s.firstName} {s.lastName}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="gov-field">
                  <label htmlFor="pRoom" className="gov-label">Hedef Oda</label>
                  <select
                    id="pRoom"
                    required
                    value={placementRoomId}
                    onChange={(e) => setPlacementRoomId(e.target.value)}
                    className="gov-input"
                  >
                    {rooms.map((r) => (
                      <option key={r.id} value={r.id}>
                        {r.buildingName} {r.roomNumber} ({r.activeOccupants}/{r.capacity})
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="gov-grid-2">
                <div className="gov-field">
                  <label htmlFor="pStart" className="gov-label">Başlangıç</label>
                  <input
                    id="pStart"
                    type="date"
                    required
                    value={placementStart}
                    onChange={(e) => setPlacementStart(e.target.value)}
                    className="gov-input"
                    style={{ fontFamily: "monospace" }}
                  />
                </div>
                <div className="gov-field">
                  <label htmlFor="pEnd" className="gov-label">Bitiş</label>
                  <input
                    id="pEnd"
                    type="date"
                    required
                    value={placementEnd}
                    onChange={(e) => setPlacementEnd(e.target.value)}
                    className="gov-input"
                    style={{ fontFamily: "monospace" }}
                  />
                </div>
              </div>

              <button type="submit" disabled={savingPlacement} className="gov-btn-primary">
                {savingPlacement ? "İşleniyor..." : "Yerleştirmeyi Kaydet"}
              </button>
            </form>
          </section>
        )}

        {activeTab === "leaves" && (
          <div className="gov-stack">
            {/* Monthly Calendar Marking Leaves */}
            <section className="gov-panel">
              <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px", marginBottom: "14px" }}>
                <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>İzin Takvimi</h2>
              </div>
              <LeaveCalendar
                leaves={allLeaves}
                selectedDate={calendarSelectedDate}
                onSelectDate={setCalendarSelectedDate}
              />
            </section>

            {/* All Student Leave Requests + Approve/Reject */}
            <section className="gov-panel gov-stack">
              <div className="gov-row" style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px" }}>
                <div>
                  <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>
                    Tüm Öğrenci İzin Talepleri ({filteredLeaves.length})
                  </h2>
                  {calendarSelectedDate && (
                    <p style={{ margin: "4px 0 0", fontSize: "12px", color: "#495057" }}>
                      Seçili tarih filtresi: <strong>{calendarSelectedDate}</strong>
                    </p>
                  )}
                </div>

                <div style={{ display: "flex", gap: "6px", flexWrap: "wrap" }}>
                  {(["ALL", "PENDING", "APPROVED", "REJECTED"] as LeaveFilter[]).map((st) => (
                    <button
                      key={st}
                      type="button"
                      onClick={() => setLeaveFilter(st)}
                      className={`gov-tab ${leaveFilter === st ? "gov-tab-active" : ""}`}
                    >
                      {st === "ALL" && "Tümü"}
                      {st === "PENDING" && `Bekleyen (${pendingCount})`}
                      {st === "APPROVED" && "Onaylanan"}
                      {st === "REJECTED" && "Reddedilen"}
                    </button>
                  ))}
                </div>
              </div>

              {filteredLeaves.length === 0 ? (
                <p style={{ margin: 0, fontSize: "13px", color: "#495057" }}>
                  Seçili filtreye uygun izin talebi bulunmuyor.
                </p>
              ) : (
                <div className="gov-table-wrap">
                  <table className="gov-table">
                    <thead>
                      <tr>
                        <th>Öğrenci</th>
                        <th>Oda</th>
                        <th>Tarih Aralığı</th>
                        <th>Neden</th>
                        <th>Durum</th>
                        <th>Karar / Açıklama</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredLeaves.map((leave) => (
                        <tr key={leave.id}>
                          <td>
                            <div style={{ fontWeight: 500 }}>{leave.studentName}</div>
                            <div style={{ fontFamily: "monospace", fontSize: "11px", color: "#495057" }}>
                              {leave.studentNumber}
                            </div>
                          </td>
                          <td style={{ fontFamily: "monospace", fontSize: "12px" }}>
                            {leave.roomNumber || "—"}
                          </td>
                          <td style={{ fontFamily: "monospace", fontSize: "12px", whiteSpace: "nowrap" }}>
                            {leave.startDate} / {leave.endDate}
                          </td>
                          <td>{leave.reason}</td>
                          <td>
                            <span className={statusBadgeClass(leave.status)}>
                              {statusText(leave.status)}
                            </span>
                          </td>
                          <td style={{ minWidth: "240px" }}>
                            {leave.status === "PENDING" ? (
                              <div className="gov-stack" style={{ gap: "6px" }}>
                                <input
                                  type="text"
                                  value={reviewComments[leave.id] ?? ""}
                                  onChange={(e) =>
                                    setReviewComments((prev) => ({ ...prev, [leave.id]: e.target.value }))
                                  }
                                  placeholder="Açıklama (isteğe bağlı)"
                                  className="gov-input"
                                  style={{ padding: "6px 8px", fontSize: "12px" }}
                                />
                                <div style={{ display: "flex", gap: "6px" }}>
                                  <button
                                    type="button"
                                    onClick={() => void handleReviewLeave(leave.id, "approve")}
                                    className="gov-btn-primary"
                                    style={{ padding: "5px 10px", fontSize: "12px" }}
                                  >
                                    Onayla
                                  </button>
                                  <button
                                    type="button"
                                    onClick={() => void handleReviewLeave(leave.id, "reject")}
                                    className="gov-btn-danger"
                                  >
                                    Reddet
                                  </button>
                                </div>
                              </div>
                            ) : (
                              <span style={{ fontSize: "12px", color: "#495057" }}>
                                {leave.staffComment || "Açıklama girilmedi"}
                              </span>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>

            {/* Date-Range On-Leave Query */}
            <section className="gov-panel gov-stack">
              <div style={{ borderBottom: "1px solid #dee2e6", paddingBottom: "10px" }}>
                <h2 style={{ margin: 0, fontSize: "16px", fontWeight: 600 }}>
                  Tarih Aralığına Göre Onaylı İzinli Öğrenciler
                </h2>
              </div>

              <form onSubmit={handleOnLeaveQuery} className="gov-grid-3">
                <div className="gov-field">
                  <label htmlFor="rStart" className="gov-label">Başlangıç</label>
                  <input
                    id="rStart"
                    type="date"
                    required
                    value={rangeStart}
                    onChange={(e) => setRangeStart(e.target.value)}
                    className="gov-input"
                    style={{ fontFamily: "monospace" }}
                  />
                </div>
                <div className="gov-field">
                  <label htmlFor="rEnd" className="gov-label">Bitiş</label>
                  <input
                    id="rEnd"
                    type="date"
                    required
                    value={rangeEnd}
                    onChange={(e) => setRangeEnd(e.target.value)}
                    className="gov-input"
                    style={{ fontFamily: "monospace" }}
                  />
                </div>
                <div style={{ display: "flex", alignItems: "flex-end", marginBottom: "12px" }}>
                  <button type="submit" className="gov-btn-secondary">Listele</button>
                </div>
              </form>

              {onLeaveList.length > 0 && (
                <div className="gov-table-wrap">
                  <table className="gov-table">
                    <thead>
                      <tr>
                        <th>Öğrenci</th>
                        <th>Oda</th>
                        <th>Tarih</th>
                        <th>Neden</th>
                      </tr>
                    </thead>
                    <tbody>
                      {onLeaveList.map((item) => (
                        <tr key={item.id}>
                          <td>
                            {item.studentName}{" "}
                            <span style={{ fontFamily: "monospace", fontSize: "11px", color: "#495057" }}>
                              ({item.studentNumber})
                            </span>
                          </td>
                          <td style={{ fontFamily: "monospace", fontSize: "12px" }}>
                            {item.roomNumber || "—"}
                          </td>
                          <td style={{ fontFamily: "monospace", fontSize: "12px" }}>
                            {item.startDate} / {item.endDate}
                          </td>
                          <td>{item.reason}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          </div>
        )}
      </main>
    </div>
  );
}