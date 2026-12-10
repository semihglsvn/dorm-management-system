import { clearSession, getSession } from "./auth";
import { ApiErrorPayload } from "./types";

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api";

export class ApiError extends Error {
  status: number;
  validationErrors?: Record<string, string>;

  constructor(message: string, status: number, validationErrors?: Record<string, string>) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.validationErrors = validationErrors;
  }
}

export async function apiFetch<T>(path: string, init: RequestInit = {}): Promise<T> {
  const session = getSession();
  const headers = new Headers(init.headers);

  if (!headers.has("Content-Type") && init.body) {
    headers.set("Content-Type", "application/json");
  }
  if (session?.token) {
    headers.set("Authorization", `Bearer ${session.token}`);
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...init,
    headers,
  });

  if (res.status === 204) {
    return undefined as T;
  }

  const rawText = await res.text();
  let parsed: unknown = null;
  if (rawText) {
    try {
      parsed = JSON.parse(rawText);
    } catch {
      parsed = rawText;
    }
  }

  if (!res.ok) {
    if (res.status === 401 && !path.startsWith("/auth/login")) {
      clearSession();
    }
    const err = (typeof parsed === "object" && parsed !== null
      ? parsed
      : {}) as ApiErrorPayload;

    const fieldErrors = err.validationErrors
      ? Object.values(err.validationErrors).join(" | ")
      : undefined;

    throw new ApiError(
      fieldErrors || err.message || `İşlem başarısız (${res.status})`,
      res.status,
      err.validationErrors
    );
  }

  return parsed as T;
}