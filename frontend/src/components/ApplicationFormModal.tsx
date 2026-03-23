import React, { useEffect, useState } from "react";
import { Application, ApplicationStage } from "../state/types";

export default function ApplicationFormModal({
  mode,
  userId,
  initial,
  onClose,
  onCreate,
  onEdit
}: {
  mode: "create" | "edit";
  userId: string;
  initial?: Application;
  onClose: () => void;
  onCreate: (payload: {
    companyName: string;
    role: string;
    dateApplied: string;
    deadline: string;
    stage: ApplicationStage;
    resumeFile?: File | null;
  }) => void | Promise<void>;
  onEdit: (applicationId: string, payload: {
    companyName: string;
    role: string;
    dateApplied: string;
    deadline: string;
    stage: ApplicationStage;
    resumeFile?: File | null;
  }) => void | Promise<void>;
}) {
  const [companyName, setCompanyName] = useState("");
  const [role, setRole] = useState("");
  const [dateApplied, setDateApplied] = useState("");
  const [deadlineLocal, setDeadlineLocal] = useState("");
  const [stage, setStage] = useState<ApplicationStage>("INTERESTED");
  const [resumeFile, setResumeFile] = useState<File | null>(null);

  const [busy, setBusy] = useState(false);
  const isEdit = mode === "edit";

  useEffect(() => {
    if (!initial) return;
    setCompanyName(initial.companyName ?? "");
    setRole(initial.role ?? "");
    setDateApplied(initial.dateApplied ?? "");
    setStage(initial.stage);

    // datetime-local expects "YYYY-MM-DDTHH:mm"
    if (initial.deadline) {
      const d = new Date(initial.deadline);
      const pad = (n: number) => String(n).padStart(2, "0");
      const local = new Date(d.getTime() - d.getTimezoneOffset() * 60000);
      const value =
        `${local.getFullYear()}-${pad(local.getMonth() + 1)}-${pad(local.getDate())}` +
        `T${pad(local.getHours())}:${pad(local.getMinutes())}`;
      setDeadlineLocal(value);
    }
  }, [initial]);

  const submit = async () => {
    if (!companyName.trim() || !role.trim() || !dateApplied || !deadlineLocal) return;

    setBusy(true);
    try {
      const deadlineIso = new Date(deadlineLocal).toISOString();

      const payload = {
        companyName: companyName.trim(),
        role: role.trim(),
        dateApplied,
        deadline: deadlineIso,
        stage,
        resumeFile
      };

      if (isEdit) {
        if (!initial) throw new Error("Missing initial application");
        await onEdit(initial.id, payload);
      } else {
        await onCreate(payload);
      }
      onClose();
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="modalOverlay" onMouseDown={(e) => (e.target === e.currentTarget ? onClose() : null)}>
      <div className="modal panel">
        <div className="modalHeader">
          <h2>{isEdit ? "Edit Application" : "Add Application"}</h2>
          <button className="iconBtn" onClick={onClose} aria-label="Close">
            ✕
          </button>
        </div>

        <div className="formGrid">
          <label className="label">
            Company Name
            <input value={companyName} onChange={(e) => setCompanyName(e.target.value)} />
          </label>

          <label className="label">
            Role
            <input value={role} onChange={(e) => setRole(e.target.value)} />
          </label>

          <label className="label">
            Date Applied
            <input type="date" value={dateApplied} onChange={(e) => setDateApplied(e.target.value)} />
          </label>

          <label className="label">
            Deadline (follow-up)
            <input
              type="datetime-local"
              value={deadlineLocal}
              onChange={(e) => setDeadlineLocal(e.target.value)}
            />
          </label>

          <label className="label">
            Stage
            <select value={stage} onChange={(e) => setStage(e.target.value as ApplicationStage)}>
              <option value="INTERESTED">Interested</option>
              <option value="APPLIED">Applied</option>
              <option value="INTERVIEWING">Interviewing</option>
              <option value="OFFER_REJECTED">Offer / Rejected</option>
            </select>
          </label>

          <label className="label">
            Resume (optional)
            <input
              type="file"
              accept=".pdf,.doc,.docx,.txt"
              onChange={(e) => setResumeFile(e.target.files?.[0] ?? null)}
            />
          </label>
        </div>

        <div className="modalFooter">
          <button className="btn" onClick={onClose} disabled={busy}>
            Cancel
          </button>
          <button className="btn primary" onClick={submit} disabled={busy}>
            {busy ? "Saving..." : "Save"}
          </button>
        </div>
      </div>
    </div>
  );
}

