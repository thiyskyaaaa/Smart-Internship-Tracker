import React from "react";
import { useDraggable } from "@dnd-kit/core";
import { Application } from "../state/types";

function formatDeadline(deadlineIso: string) {
  try {
    const d = new Date(deadlineIso);
    return d.toLocaleString();
  } catch {
    return deadlineIso;
  }
}

export default function ApplicationCard({
  app,
  onEdit = () => {},
  onDelete = () => {},
  onAnalyze = () => {},
  compact
}: {
  app: Application;
  onEdit?: () => void;
  onDelete?: () => void;
  onAnalyze?: () => void;
  compact?: boolean;
}) {
  const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
    id: app.id,
    data: { applicationId: app.id }
  });

  const style: React.CSSProperties = {
    transform: transform
      ? `translate3d(${Math.round(transform.x)}px, ${Math.round(transform.y)}px, 0)`
      : undefined,
    opacity: isDragging ? 0.6 : 1
  };

  return (
    <div ref={setNodeRef} style={style} className={`card ${compact ? "cardCompact" : ""}`}>
      <div className="cardDragHandle" {...attributes} {...listeners}>
        <div className="dragHint">Drag</div>
      </div>

      <div className="cardMain">
        <div className="cardCompany">{app.companyName}</div>
        <div className="cardRole">{app.role}</div>
        <div className="cardMeta">
          <div>
            Applied: <span className="mono">{app.dateApplied}</span>
          </div>
          <div>
            Deadline: <span className="mono">{formatDeadline(app.deadline)}</span>
          </div>
        </div>
        {app.latestResumeDocumentId ? (
          <div className="cardHint">Resume: uploaded</div>
        ) : (
          <div className="cardHint subtle">Resume: not uploaded</div>
        )}
      </div>

      <div className="cardActions">
        <button className="btn" onClick={onEdit}>
          Edit
        </button>
        <button className="btn" onClick={onAnalyze} title="AI analyze job description/resume text">
          AI
        </button>
        <button className="btn danger" onClick={onDelete}>
          Delete
        </button>
      </div>
    </div>
  );
}

