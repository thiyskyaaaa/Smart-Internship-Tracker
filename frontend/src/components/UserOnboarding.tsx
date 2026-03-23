import React, { useState } from "react";

export default function UserOnboarding({
  onCreate,
  error
}: {
  onCreate: (email: string) => void | Promise<void>;
  error: string | null;
}) {
  const [email, setEmail] = useState("");
  const [busy, setBusy] = useState(false);

  const submit = async () => {
    setBusy(true);
    try {
      const trimmed = email.trim().toLowerCase();
      await onCreate(trimmed);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card panel">
      <h2>Get started</h2>
      <p className="subtle">Create a user profile to enable your Kanban tracker and reminders.</p>

      <label className="label">
        Email
        <input
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="you@example.com"
        />
      </label>

      {error ? <div className="error">{error}</div> : null}

      <button className="btn primary" onClick={submit} disabled={busy || !email.trim()}>
        {busy ? "Creating..." : "Create profile"}
      </button>
    </div>
  );
}

