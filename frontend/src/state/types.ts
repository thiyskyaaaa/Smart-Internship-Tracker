export type ApplicationStage = "INTERESTED" | "APPLIED" | "INTERVIEWING" | "OFFER_REJECTED";

export interface UserSession {
  id: string; // UUID
  email: string;
}

export interface Application {
  id: string; // UUID
  companyName: string;
  role: string;
  dateApplied: string; // YYYY-MM-DD
  deadline: string; // ISO string
  stage: ApplicationStage;
  updatedAt?: string; // ISO string
  lastRemindedAt?: string | null;
  latestResumeDocumentId?: string | null;
}

