# ResumeForge — Java Resume Generator

A **plain Java** web application that generates professional PDF resumes through a polished multi-step browser form.

No frameworks. No external libraries. Pure Java + HTML/CSS/JS.

---

## Features

- 📝 6-step guided form — personal info, experience, education, skills, projects, certifications
- 📄 Generates a styled PDF with a navy header, section dividers, skill pills, and bullet points
- 🖥️ Built-in HTTP server using Java's `com.sun.net.httpserver.HttpServer`
- 🔧 Zero dependencies — no Spring, no Maven, no external JARs
- 🏗️ Bootstrap build script (`Build.java`) works with a plain JRE — no `javac` on PATH needed

---

## Requirements

- Java 11 or later (JRE is sufficient — full JDK not required)
- A modern web browser

---

## Quick Start

### 1. Build
```bash
java Build.java
```
This compiles all sources, copies static assets, and produces `out/jar/resume-generator.jar`.

### 2. Run
```bash
java -jar out/jar/resume-generator.jar
```

### 3. Open in browser
```
http://localhost:8080
```

### One-liner (build + run)
```bash
bash run-dev.sh
```

### Custom port
```bash
java -jar out/jar/resume-generator.jar 9090
```

---

## Project Structure

```
resume-generator/
├── Build.java                          ← Bootstrap compiler (run with `java Build.java`)
├── build.sh                            ← Thin wrapper around Build.java
├── run-dev.sh                          ← Build + run in one step
├── src/
│   └── main/
│       ├── java/com/resumegen/
│       │   ├── Main.java               ← HTTP server entry point
│       │   ├── model/
│       │   │   └── ResumeData.java     ← Resume data model (POJO)
│       │   ├── handler/
│       │   │   ├── GenerateHandler.java← POST /api/generate → PDF bytes
│       │   │   └── StaticFileHandler.java ← Serves HTML/CSS/JS
│       │   ├── pdf/
│       │   │   └── ResumePdfGenerator.java ← Pure Java PDF writer
│       │   └── util/
│       │       └── JsonParser.java     ← Lightweight JSON deserializer
│       └── resources/static/
│           ├── index.html              ← Multi-step form UI
│           ├── style.css               ← Styles
│           └── app.js                  ← Form logic + API call
└── out/                                ← Build output (generated)
    ├── classes/
    └── jar/
        └── resume-generator.jar
```

---

## API

### `POST /api/generate`
**Content-Type:** `application/json`

**Request body:**
```json
{
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "phone": "+1 555 000 0000",
  "location": "New York, NY",
  "linkedin": "linkedin.com/in/janedoe",
  "website": "janedoe.dev",
  "summary": "Experienced software engineer...",
  "skills": ["Java", "React", "PostgreSQL"],
  "certifications": ["AWS Solutions Architect"],
  "experience": [
    {
      "title": "Senior Engineer",
      "company": "Acme Corp",
      "location": "San Francisco, CA",
      "startDate": "Jan 2022",
      "endDate": "Present",
      "bullets": ["Led migration to microservices", "Reduced latency by 35%"]
    }
  ],
  "education": [
    {
      "degree": "B.S. Computer Science",
      "school": "MIT",
      "location": "Cambridge, MA",
      "graduationYear": "2019",
      "gpa": "3.8"
    }
  ],
  "projects": [
    {
      "name": "OpenTrack",
      "description": "Real-time shipment tracking platform",
      "techStack": "Java, React, Kafka",
      "link": "github.com/janedoe/opentrack"
    }
  ]
}
```

**Response:** `application/pdf` — binary PDF file

---

## How the PDF is Generated

`ResumePdfGenerator.java` writes a PDF 1.4 file from scratch using the PDF specification's text-based format:
- Page layout with A4 dimensions (595 × 842 pt)
- Built-in Helvetica and Helvetica-Bold fonts
- Navy header band, section rules, skill pill badges
- Text wrapping, page-break detection, right-aligned dates
- No iText, PDFBox, or any other library

---

## Extending

| What to change | Where |
|---|---|
| Resume sections / fields | `ResumeData.java` + `index.html` + `app.js` |
| PDF layout / styling | `ResumePdfGenerator.java` |
| Add a new API endpoint | Create a new `HttpHandler` + register in `Main.java` |
| Parse new JSON fields | `JsonParser.java` |
