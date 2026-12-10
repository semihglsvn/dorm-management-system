"use client";

import { useMemo, useState } from "react";
import { LeaveRequestItem } from "@/lib/types";

interface LeaveCalendarProps {
  leaves: LeaveRequestItem[];
  selectedDate: string | null;
  onSelectDate: (isoDate: string | null) => void;
}

const WEEKDAYS = ["Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"];
const MONTHS_TR = [
  "Ocak",
  "Şubat",
  "Mart",
  "Nisan",
  "Mayıs",
  "Haziran",
  "Temmuz",
  "Ağustos",
  "Eylül",
  "Ekim",
  "Kasım",
  "Aralık",
];

function formatIsoDate(year: number, monthZeroBased: number, day: number): string {
  const m = String(monthZeroBased + 1).padStart(2, "0");
  const d = String(day).padStart(2, "0");
  return `${year}-${m}-${d}`;
}

export default function LeaveCalendar({
  leaves,
  selectedDate,
  onSelectDate,
}: LeaveCalendarProps) {
  const initialDate = useMemo(() => {
    if (leaves.length > 0 && leaves[0].startDate) {
      const [y, m] = leaves[0].startDate.split("-").map(Number);
      if (y && m) return { year: y, month: m - 1 };
    }
    const now = new Date();
    return { year: now.getFullYear(), month: now.getMonth() };
  }, [leaves]);

  const [cursor, setCursor] = useState(initialDate);

  const daysInMonth = new Date(cursor.year, cursor.month + 1, 0).getDate();
  const firstDayJs = new Date(cursor.year, cursor.month, 1).getDay(); // 0=Sun..6=Sat
  const leadingBlanks = (firstDayJs + 6) % 7; // Monday = 0

  function prevMonth() {
    setCursor((prev) =>
      prev.month === 0 ? { year: prev.year - 1, month: 11 } : { year: prev.year, month: prev.month - 1 }
    );
  }

  function nextMonth() {
    setCursor((prev) =>
      prev.month === 11 ? { year: prev.year + 1, month: 0 } : { year: prev.year, month: prev.month + 1 }
    );
  }

  const cells: Array<number | null> = [
    ...Array.from({ length: leadingBlanks }, () => null),
    ...Array.from({ length: daysInMonth }, (_, i) => i + 1),
  ];

  return (
    <div className="gov-stack">
      <div className="gov-row">
        <div>
          <strong style={{ fontSize: "14px" }}>
            {MONTHS_TR[cursor.month]} {cursor.year}
          </strong>
          <span style={{ marginLeft: "10px", fontSize: "12px", color: "#495057" }}>
            Tarihe tıklayarak o gün izinli/talepli öğrencileri filtreleyin
          </span>
        </div>

        <div style={{ display: "flex", gap: "6px" }}>
          {selectedDate && (
            <button type="button" onClick={() => onSelectDate(null)} className="gov-btn-secondary">
              Tarih Filtresini Temizle ({selectedDate})
            </button>
          )}
          <button type="button" onClick={prevMonth} className="gov-btn-secondary">
            Önceki Ay
          </button>
          <button type="button" onClick={nextMonth} className="gov-btn-secondary">
            Sonraki Ay
          </button>
        </div>
      </div>

      <div className="gov-cal-grid">
        {WEEKDAYS.map((dayName) => (
          <div key={dayName} className="gov-cal-head">
            {dayName}
          </div>
        ))}

        {cells.map((dayNum, index) => {
          if (dayNum === null) {
            return <div key={`blank-${index}`} className="gov-cal-empty" />;
          }

          const iso = formatIsoDate(cursor.year, cursor.month, dayNum);
          const matching = leaves.filter(
            (lv) => lv.status !== "REJECTED" && lv.startDate <= iso && lv.endDate >= iso
          );
          const approvedCount = matching.filter((lv) => lv.status === "APPROVED").length;
          const pendingCount = matching.filter((lv) => lv.status === "PENDING").length;
          const isSelected = selectedDate === iso;

          return (
            <button
              key={iso}
              type="button"
              onClick={() => onSelectDate(isSelected ? null : iso)}
              className={`gov-cal-day ${approvedCount > 0 ? "gov-cal-day-has-approved" : ""} ${
                isSelected ? "gov-cal-day-selected" : ""
              }`}
            >
              <span style={{ fontFamily: "monospace", fontSize: "12px", fontWeight: 600 }}>
                {dayNum}
              </span>
              <div style={{ display: "flex", flexDirection: "column", alignItems: "flex-start" }}>
                {approvedCount > 0 && (
                  <span className="gov-cal-pill">{approvedCount} Onaylı</span>
                )}
                {pendingCount > 0 && (
                  <span className="gov-cal-pill gov-cal-pill-pending">{pendingCount} Bekleyen</span>
                )}
              </div>
            </button>
          );
        })}
      </div>
    </div>
  );
}