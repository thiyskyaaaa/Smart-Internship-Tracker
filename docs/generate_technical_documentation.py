from reportlab.lib.pagesizes import A4
from reportlab.pdfgen import canvas


def draw_box(c, x, y, w, h, title, subtitle=None):
    c.rect(x, y, w, h, stroke=1, fill=0)
    c.setFont("Helvetica-Bold", 11)
    c.drawString(x + 8, y + h - 18, title)
    if subtitle:
        c.setFont("Helvetica", 9)
        c.drawString(x + 8, y + h - 34, subtitle)


def draw_arrow(c, x1, y1, x2, y2):
    c.line(x1, y1, x2, y2)
    # Simple arrow head
    c.drawString((x1 + x2) / 2, (y1 + y2) / 2, "")


def main():
    out_path = "technical-documentation.pdf"
    c = canvas.Canvas(out_path, pagesize=A4)
    w, h = A4

    # Title
    c.setFont("Helvetica-Bold", 16)
    c.drawString(45, h - 50, "Smart Internship Tracker - Technical Documentation")
    c.setFont("Helvetica", 10)
    c.drawString(45, h - 68, "Architecture, Database Schema, and Security Notes")

    # Architecture Diagram
    c.setFont("Helvetica-Bold", 13)
    c.drawString(45, h - 105, "1) Architecture Diagram")

    left_x = 60
    top_y = h - 190
    box_w = 170
    box_h = 60

    react_x = left_x
    react_y = top_y
    backend_x = 250
    backend_y = top_y
    supabase_x = 440
    supabase_y = top_y
    hf_x = 630
    hf_y = top_y + 30  # a bit lower
    gmail_x = 630
    gmail_y = top_y - 30  # a bit higher

    draw_box(c, react_x, react_y, box_w, box_h, "React Frontend", "Vercel")
    draw_box(c, backend_x, backend_y, box_w, box_h, "Spring Boot Backend", "Render")
    draw_box(c, supabase_x, supabase_y, box_w, box_h, "Supabase Postgres", "Managed DB")
    draw_box(c, hf_x, hf_y, box_w, box_h, "HuggingFace API", "NLP Inference")
    draw_box(c, gmail_x, gmail_y, box_w, box_h, "Gmail SMTP", "Deadline Emails")

    # Arrows (simplified)
    c.setLineWidth(1)
    c.line(react_x + box_w, react_y + box_h / 2, backend_x, backend_y + box_h / 2)
    c.line(backend_x + box_w, backend_y + box_h / 2, supabase_x, supabase_y + box_h / 2)
    c.line(backend_x + box_w / 2, backend_y, hf_x, hf_y + box_h / 2)
    c.line(backend_x + box_w / 2, backend_y + box_h, gmail_x, gmail_y + box_h / 2)

    # Text explanation
    c.setFont("Helvetica-Bold", 12)
    c.drawString(45, h - 280, "Flow (high level):")
    c.setFont("Helvetica", 10)
    c.drawString(
        60,
        h - 300,
        "1. Browser uses REST calls to Spring Boot (CRUD + resume upload + AI analyze)."
    )
    c.drawString(
        60,
        h - 315,
        "2. Backend persists internship applications and resume metadata in Supabase."
    )
    c.drawString(
        60,
        h - 330,
        "3. Scheduled job queries deadlines within 24 hours and emails the user via Gmail SMTP."
    )
    c.drawString(
        60,
        h - 345,
        "4. AI endpoint calls HuggingFace Inference API to extract key skills and generate feedback."
    )

    # Database Schema
    c.setFont("Helvetica-Bold", 13)
    c.drawString(45, 420, "2) Database Schema (ERD)")

    # Entities
    user_x, user_y = 60, 340
    apps_x, apps_y = 210, 340
    docs_x, docs_y = 390, 340
    entity_w, entity_h = 160, 60

    draw_box(c, user_x, user_y, entity_w, entity_h, "users", "id (uuid), email")
    draw_box(c, apps_x, apps_y, entity_w, entity_h, "applications", "id, user_id, stage, deadline")
    draw_box(c, docs_x, docs_y, entity_w, entity_h, "resume_documents", "id, application_id, stored_path")

    # Relations arrows
    c.setLineWidth(1)
    c.line(user_x + entity_w, user_y + entity_h / 2, apps_x, apps_y + entity_h / 2)
    c.line(apps_x + entity_w, apps_y + entity_h / 2, docs_x, docs_y + entity_h / 2)

    # Relation text
    c.setFont("Helvetica", 10)
    c.drawString(60, 300, "users (1) -> applications (many)")
    c.drawString(60, 285, "applications (1) -> resume_documents (many)")

    # Security Report
    c.setFont("Helvetica-Bold", 13)
    c.drawString(45, 240, "3) Security Report (Secrets Management)")

    c.setFont("Helvetica", 10)
    lines = [
        "API keys and credentials are never hard-coded.",
        "Backend reads secrets from environment variables (e.g., SMTP password, Supabase JDBC URL, HuggingFace token).",
        "Spring Boot uses `application.properties` placeholders to bind env vars at runtime.",
        "Render/Render.com environment variables should be configured for:",
        "- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`",
        "- `GMAIL_SMTP_USERNAME`, `GMAIL_SMTP_PASSWORD` (app password), optional `GMAIL_FROM_ADDRESS`",
        "- `HUGGINGFACE_API_TOKEN`, optional `HUGGINGFACE_API_MODEL`",
        "Frontend reads only the public API base URL via `VITE_API_URL` (safe for Vercel).",
        "Never commit `.env` files or service account secrets to GitHub."
    ]
    y = 220
    for line in lines:
        c.drawString(60, y, line)
        y -= 13

    c.showPage()
    c.save()


if __name__ == "__main__":
    main()

