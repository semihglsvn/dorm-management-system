"use client";

import { DormRoom } from "@/lib/types";

interface RoomBedMapProps {
  rooms: DormRoom[];
  selectedRoomId: number | null;
  onSelectRoom: (room: DormRoom) => void;
}

export default function RoomBedMap({ rooms, selectedRoomId, onSelectRoom }: RoomBedMapProps) {
  if (rooms.length === 0) {
    return <div className="gov-panel-muted">Kayıtlı oda bulunamadı.</div>;
  }

  return (
    <div className="gov-grid-3">
      {rooms.map((room) => {
        const isSelected = room.id === selectedRoomId;
        const slots = Array.from({ length: Math.max(room.capacity, 0) }, (_, idx) => idx);

        return (
          <button
            key={room.id}
            type="button"
            onClick={() => onSelectRoom(room)}
            className={`gov-room-card ${isSelected ? "gov-room-card-selected" : ""}`}
          >
            <div className="gov-row">
              <div>
                <div style={{ fontSize: "11px", fontFamily: "monospace", color: "#495057" }}>
                  {room.buildingName}
                </div>
                <div style={{ fontSize: "15px", fontWeight: 600, fontFamily: "monospace" }}>
                  Oda {room.roomNumber}
                </div>
              </div>
              <span
                style={{
                  fontSize: "11px",
                  fontFamily: "monospace",
                  backgroundColor: "#e9ecef",
                  padding: "3px 8px",
                  borderRadius: "4px",
                }}
              >
                {room.activeOccupants}/{room.capacity} Dolu
              </span>
            </div>

            <div style={{ marginTop: "10px", paddingTop: "10px", borderTop: "1px solid #e9ecef" }}>
              <div style={{ fontSize: "11px", color: "#495057" }}>
                Boş Yatak: <strong>{room.availableSpots}</strong>
              </div>
              <div className="gov-beds">
                {slots.map((idx) => {
                  const occupied = idx < room.activeOccupants;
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

            {room.features && (
              <div style={{ marginTop: "10px", fontSize: "12px", color: "#495057" }}>
                {room.features}
              </div>
            )}
          </button>
        );
      })}
    </div>
  );
}