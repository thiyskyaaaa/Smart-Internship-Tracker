import React, { useEffect, useMemo, useState } from "react";
import { Application, ApplicationStage, UserSession } from "./state/types";
import { createUser, getStoredSession, listApplications, setStoredSession } from "./state/api";
import UserOnboarding from "./components/UserOnboarding";
import KanbanBoard from "./components/KanbanBoard";

export default function App() {
  const [session, setSession] = useState<UserSession | null>(() => getStoredSession());
  const [applications, setApplications] = useState<Application[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const stages: ApplicationStage[] = useMemo(
    () => ["INTERESTED", "APPLIED", "INTERVIEWING", "OFFER_REJECTED"],
    []
  );

  useEffect(() => {
    if (!session) return;
    setLoading(true);
    setError(null);
    listApplications(session.id)
      .then(setApplications)
      .catch((e) => setError(e?.message ?? "Failed to load applications"))
      .finally(() => setLoading(false));
  }, [session]);

  const refresh = () => {
    if (!session) return;
    setLoading(true);
    setError(null);
    listApplications(session.id)
      .then(setApplications)
      .catch((e) => setError(e?.message ?? "Failed to load applications"))
      .finally(() => setLoading(false));
  };

  if (!session) {
    return (
      <div className="app">
        <UserOnboarding
          onCreate={(email) =>
            createUser(email).then((u) => {
              setSession(u);
              setStoredSession(u);
            })
          }
          error={error}
        />
      </div>
    );
  }

  return (
    <div className="app">
      <header className="header">
        <div>
          <h1>Smart Internship Tracker</h1>
          <div className="subtle">Signed in as {session.email}</div>
        </div>
        <div className="headerActions">
          <button className="btn" onClick={refresh} disabled={loading}>
            {loading ? "Loading..." : "Refresh"}
          </button>
        </div>
      </header>

      {error ? <div className="error">{error}</div> : null}

      <KanbanBoard
        stages={stages}
        userId={session.id}
        applications={applications}
        setApplications={setApplications}
      />
    </div>
  );
}

