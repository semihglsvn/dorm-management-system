export type Role = "STUDENT" | "STAFF";
export type LeaveStatus = "PENDING" | "APPROVED" | "REJECTED";

export interface AuthResponse {
  token: string;
  userId: number;
  username: string;
  role: Role;
  displayName: string;
}

export interface MessageResponse {
  message: string;
}

export interface RoommateSummary {
  studentId: number;
  studentNumber: string;
  fullName: string;
  phone: string | null;
  email: string;
}

export interface StudentProfile {
  id: number;
  username: string;
  email: string;
  phone: string | null;
  studentNumber: string;
  firstName: string;
  lastName: string;
  address: string | null;
  currentBuilding: string | null;
  currentRoomNumber: string | null;
  currentRoomCapacity: number | null;
  placementStartDate: string | null;
  placementEndDate: string | null;
  roommates: RoommateSummary[];
}

export interface StudentCreatedResponse {
  student: StudentProfile;
  emailSent: boolean;
}

export interface DormRoom {
  id: number;
  buildingName: string;
  roomNumber: string;
  capacity: number;
  activeOccupants: number;
  availableSpots: number;
  features: string | null;
}

export interface RoomPlacement {
  id: number;
  studentId: number;
  studentNumber: string;
  studentName: string;
  roomId: number;
  buildingName: string;
  roomNumber: string;
  startDate: string;
  endDate: string;
  active: boolean;
}

export interface LeaveRequestItem {
  id: number;
  studentId: number;
  studentNumber: string;
  studentName: string;
  roomNumber: string | null;
  startDate: string;
  endDate: string;
  reason: string;
  staffComment: string | null;
  status: LeaveStatus;
  createdAt: string;
}

export interface ApiErrorPayload {
  status?: number;
  error?: string;
  message?: string;
  validationErrors?: Record<string, string>;
}