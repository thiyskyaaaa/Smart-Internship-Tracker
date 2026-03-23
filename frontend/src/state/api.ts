import { Application, ApplicationStage, UserSession } from "./types";

const API_BASE_URL =
  import.meta.env.VITE_API_URL?.toString() ?? "http://localhost:8080";

function withUserHeader(init: RequestInit, userId: string) {
  const headers = new Headers(init.headers);
  headers.set("X-User-Id", userId);
  return { ...init, headers };
}

async function apiJson<T>(res: Response): Promise<T> {
  const contentType = res.headers.get("content-type") ?? "";
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`API error ${res.status}: ${text || contentType}`);
  }
  if (!contentType.includes("application/json")) {
    throw new Error(`Unexpected response type: ${contentType}`);
  }
  return (await res.json()) as T;
}

export async function createUser(email: string): Promise<UserSession> {
  const res = await fetch(`${API_BASE_URL}/api/users`, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ email })
  });
  const data = await apiJson<{ id: string; email: string }>(res);
  return { id: data.id, email: data.email };
}

export async function listApplications(userId: string): Promise<Application[]> {
  const res = await fetch(`${API_BASE_URL}/api/applications`, {
    method: "GET",
    headers: { "X-User-Id": userId }
  });
  return apiJson<Application[]>(res);
}

export async function createApplication(
  userId: string,
  payload: {
    companyName: string;
    role: string;
    dateApplied: string; // YYYY-MM-DD
    deadline: string; // ISO string
    stage?: ApplicationStage;
  }
): Promise<Application> {
  const res = await fetch(`${API_BASE_URL}/api/applications`, {
    method: "POST",
    headers: { "content-type": "application/json", "X-User-Id": userId },
    body: JSON.stringify(payload)
  });
  return apiJson<Application>(res);
}

export async function updateApplication(
  userId: string,
  applicationId: string,
  payload: Partial<{
    companyName: string;
    role: string;
    dateApplied: string;
    deadline: string;
    stage: ApplicationStage;
  }>
): Promise<Application> {
  const res = await fetch(`${API_BASE_URL}/api/applications/${applicationId}`, {
    method: "PUT",
    headers: { "content-type": "application/json", "X-User-Id": userId },
    body: JSON.stringify(payload)
  });
  return apiJson<Application>(res);
}

export async function deleteApplication(
  userId: string,
  applicationId: string
): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/applications/${applicationId}`, {
    method: "DELETE",
    headers: { "X-User-Id": userId }
  });
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`Delete failed ${res.status}: ${text}`);
  }
}

export async function uploadResume(
  userId: string,
  applicationId: string,
  file: File
): Promise<{ resumeDocumentId: string; originalFilename: string; uploadedAt: string }> {
  const form = new FormData();
  form.set("file", file);

  const res = await fetch(`${API_BASE_URL}/api/applications/${applicationId}/resume`, {
    method: "POST",
    headers: { "X-User-Id": userId },
    body: form
  });

  return apiJson(res);
}

export async function deleteLatestResume(userId: string, applicationId: string): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/applications/${applicationId}/resume`, {
    method: "DELETE",
    headers: { "X-User-Id": userId }
  });
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`Resume delete failed ${res.status}: ${text}`);
  }
}

export async function analyzeText(text: string): Promise<{ keySkills: string[]; feedback: string }> {
  const res = await fetch(`${API_BASE_URL}/api/ai/analyze`, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ text })
  });
  return apiJson(res);
}

export function getStoredSession(): UserSession | null {
  try {
    const raw = localStorage.getItem("careerai_session");
    if (!raw) return null;
    return JSON.parse(raw) as UserSession;
  } catch {
    return null;
  }
}

export function setStoredSession(session: UserSession) {
  localStorage.setItem("careerai_session", JSON.stringify(session));
}

