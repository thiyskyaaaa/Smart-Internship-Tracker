import React, { useMemo, useState } from "react";
import { DndContext, DragOverlay, closestCenter, DragEndEvent, useDroppable } from "@dnd-kit/core";
import { Application, ApplicationStage } from "../state/types";
import ApplicationCard from "./ApplicationCard";
import { updateApplication, deleteApplication, createApplication, uploadResume } from "../state/api";
import ApplicationFormModal from "./ApplicationFormModal";
import AnalyzeModal from "./AnalyzeModal";

function stageLabel(stage: ApplicationStage) {
  switch (stage) {
    case "INTERESTED":
      return "Interested";
    case "APPLIED":
      return "Applied";
    case "INTERVIEWING":
      return "Interviewing";
    case "OFFER_REJECTED":
      return "Offer / Rejected";
  }
}

export default function KanbanBoard({
  stages,
  userId,
  applications,
  setApplications
}: {
  stages: ApplicationStage[];
  userId: string;
  applications: Application[];
  setApplications: React.Dispatch<React.SetStateAction<Application[]>>;
}) {
  const [activeId, setActiveId] = useState<string | null>(null);
  const [formOpen, setFormOpen] = useState(false);
  const [formMode, setFormMode] = useState<"create" | "edit">("create");
  const [selectedApp, setSelectedApp] = useState<Application | null>(null);

  const [analyzeOpen, setAnalyzeOpen] = useState(false);
  const [analyzeSeed, setAnalyzeSeed] = useState("");

  const [analyzingApp, setAnalyzingApp] = useState<Application | null>(null);

  const stageToApps = useMemo(() => {
    const map = new Map<ApplicationStage, Application[]>();
    for (const s of stages) map.set(s, []);
    for (const app of applications) {
      if (!map.has(app.stage)) map.set(app.stage, []);
      map.get(app.stage)!.push(app);
    }
    for (const [, list] of map) {
      list.sort((a, b) => (b.updatedAt ?? "").localeCompare(a.updatedAt ?? ""));
    }
    return map;
  }, [applications, stages]);

  const activeApp = useMemo(
    () => (activeId ? applications.find((a) => a.id === activeId) ?? null : null),
    [activeId, applications]
  );

  const openCreate = () => {
    setSelectedApp(null);
    setFormMode("create");
    setFormOpen(true);
  };

  const openEdit = (app: Application) => {
    setSelectedApp(app);
    setFormMode("edit");
    setFormOpen(true);
  };

  const openAnalyze = (app: Application) => {
    setAnalyzingApp(app);
    setAnalyzeSeed("");
    setAnalyzeOpen(true);
  };

  const handleDragEnd = async (event: DragEndEvent) => {
    const { active, over } = event;
    setActiveId(null);
    if (!over) return;

    const appId = String(active.id);
    const newStage = over.id as ApplicationStage;
    const app = applications.find((a) => a.id === appId);
    if (!app) return;
    if (app.stage === newStage) return;

    // Optimistic update
    const prev = applications;
    const next = prev.map((a) => (a.id === appId ? { ...a, stage: newStage } : a));
    setApplications(next);

    try {
      await updateApplication(userId, appId, { stage: newStage });
    } catch (e: any) {
      // Revert on failure
      setApplications(prev);
      alert(e?.message ?? "Failed to move card");
    }
  };

  const deleteApp = async (appId: string) => {
    if (!confirm("Delete this application?")) return;
    await deleteApplication(userId, appId);
    setApplications((prev) => prev.filter((a) => a.id !== appId));
  };

  const onCreateSubmit = async (payload: {
    companyName: string;
    role: string;
    dateApplied: string;
    deadline: string;
    stage: ApplicationStage;
    resumeFile?: File | null;
  }) => {
    const created = await createApplication(userId, payload);
    setApplications((prev) => [created, ...prev]);
    if (payload.resumeFile) {
      await uploadResume(userId, created.id, payload.resumeFile);
    }
  };

  const onEditSubmit = async (appId: string, payload: {
    companyName: string;
    role: string;
    dateApplied: string;
    deadline: string;
    stage: ApplicationStage;
    resumeFile?: File | null;
  }) => {
    const updated = await updateApplication(userId, appId, payload);
    setApplications((prev) => prev.map((a) => (a.id === appId ? updated : a)));
    if (payload.resumeFile) {
      await uploadResume(userId, appId, payload.resumeFile);
    }
  };

  return (
    <div className="boardWrap">
      <div className="boardHeader">
        <button className="btn primary" onClick={openCreate}>
          + Add Application
        </button>
        <div className="subtle">Drag cards between stages. Deadlines trigger Gmail reminders.</div>
      </div>

      <DndContext
        collisionDetection={closestCenter}
        onDragStart={(e) => setActiveId(String(e.active.id))}
        onDragEnd={handleDragEnd}
      >
        <div className="board">
          {stages.map((stage) => (
            <StageColumn
              key={stage}
              stage={stage}
              apps={stageToApps.get(stage) ?? []}
              stageLabel={stageLabel(stage)}
            >
              {stageToApps.get(stage)?.map((app) => (
                <ApplicationCard
                  key={app.id}
                  app={app}
                  onEdit={() => openEdit(app)}
                  onDelete={() => deleteApp(app.id)}
                  onAnalyze={() => openAnalyze(app)}
                />
              ))}
            </StageColumn>
          ))}
        </div>

        <DragOverlay>
          {activeApp ? <ApplicationCard app={activeApp} compact /> : null}
        </DragOverlay>
      </DndContext>

      {formOpen ? (
        <ApplicationFormModal
          mode={formMode}
          userId={userId}
          initial={selectedApp ?? undefined}
          onClose={() => setFormOpen(false)}
          onCreate={onCreateSubmit}
          onEdit={async (appId, payload) => {
            await onEditSubmit(appId, payload);
          }}
        />
      ) : null}

      {analyzeOpen && analyzingApp ? (
        <AnalyzeModal
          open={analyzeOpen}
          onClose={() => setAnalyzeOpen(false)}
          seed={analyzeSeed}
          app={analyzingApp}
        />
      ) : null}
    </div>
  );
}

function StageColumn({
  stage,
  stageLabel,
  apps,
  children
}: {
  stage: ApplicationStage;
  stageLabel: string;
  apps: Application[];
  children?: React.ReactNode;
}) {
  const { setNodeRef, isOver } = useDroppable({ id: stage });

  return (
    <div className={`column ${isOver ? "columnOver" : ""}`} ref={setNodeRef}>
      <div className="columnTitle">
        <div>{stageLabel}</div>
        <div className="badge">{apps.length}</div>
      </div>
      <div className="columnBody">{children}</div>
    </div>
  );
}

