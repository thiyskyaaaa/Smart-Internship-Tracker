import React, { useEffect, useState } from "react";
import { Application } from "../state/types";
import { analyzeText } from "../state/api";

export default function AnalyzeModal({
  open,
  onClose,
  seed,
  app
}: {
  open: boolean;
  onClose: () => void;
  seed: string;
  app: Application;
}) {
  const [text, setText] = useState(seed);
  const [busy, setBusy] = useState(false);
  const [keySkills, setKeySkills] = useState<string[]>([]);
  const [feedback, setFeedback] = useState<string>("");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!open) return;
    setText(seed);
    setKeySkills([]);
    setFeedback("");
    setError(null);
  }, [open, seed]);

  const run = async () => {
    const trimmed = text.trim();
    if (!trimmed) return;

    setBusy(true);
    setError(null);
    try {
      const resp = await analyzeText(trimmed);
      setKeySkills(resp.keySkills ?? []);
      setFeedback(resp.feedback ?? "");
    } catch (e: any) {
      setError(e?.message ?? "AI analyze failed");
    } finally {
      setBusy(false);
    }
  };

  if (!open) return null;

  return (
    <div className="modalOverlay" onMouseDown={(e) => (e.target === e.currentTarget ? onClose() : null)}>
      <div className="modal panel wide">
        <div className="modalHeader">
          <h2>Smart Feedback (AI)</h2>
          <button className="iconBtn" onClick={onClose} aria-label="Close">
            ✕
          </button>
        </div>

        <div className="subtle">
          For: <span className="mono">{app.companyName}</span> / <span className="mono">{app.role}</span>
        </div>

        <div className="formGrid">
          <label className="label" style={{ gridColumn: "1 / -1" }}>
            Paste job description or your resume text
            <textarea
              rows={8}
              value={text}
              onChange={(e) => setText(e.target.value)}
              placeholder="Paste text here..."
            />
          </label>
        </div>

        {error ? <div className="error" style={{ marginTop: 12 }}>{error}</div> : null}

        {keySkills.length ? (
          <div style={{ marginTop: 14 }}>
            <div className="sectionTitle">Key Skills Detected</div>
            <div className="chipRow">
              {keySkills.map((s, idx) => (
                <span key={`${s}-${idx}`} className="chip">
                  {s}
                </span>
              ))}
            </div>
          </div>
        ) : null}

        {feedback ? (
          <div style={{ marginTop: 14 }}>
            <div className="sectionTitle">Feedback</div>
            <pre className="feedbackBox">{feedback}</pre>
          </div>
        ) : null}

        <div className="modalFooter">
          <button className="btn" onClick={onClose} disabled={busy}>
            Close
          </button>
          <button className="btn primary" onClick={run} disabled={busy || !text.trim()}>
            {busy ? "Analyzing..." : "Analyze"}
          </button>
        </div>
      </div>
    </div>
  );
}

