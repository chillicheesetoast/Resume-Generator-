package com.resumegen.pdf;

import com.resumegen.model.ResumeData;

import java.io.*;
import java.util.*;

/**
 * Generates a professional PDF resume using pure Java.
 * Implements a subset of the PDF specification — no external libraries needed.
 */
public class ResumePdfGenerator {

    // Page dimensions (A4 in points: 595 x 842)
    private static final float PAGE_WIDTH = 595f;
    private static final float PAGE_HEIGHT = 842f;
    private static final float MARGIN_LEFT = 50f;
    private static final float MARGIN_RIGHT = 50f;
    private static final float MARGIN_TOP = 50f;
    private static final float MARGIN_BOTTOM = 50f;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT;

    // Fonts (PDF built-in)
    private static final String FONT_REGULAR = "Helvetica";
    private static final String FONT_BOLD = "Helvetica-Bold";

    // Colors (RGB 0-1)
    private static final String COLOR_PRIMARY = "0.1 0.2 0.5"; // deep navy
    private static final String COLOR_ACCENT = "0.18 0.49 0.75"; // steel blue
    private static final String COLOR_TEXT = "0.15 0.15 0.15"; // near-black
    private static final String COLOR_LIGHT = "0.55 0.55 0.55"; // gray
    private static final String COLOR_WHITE = "1 1 1";
    private static final String COLOR_RULE = "0.75 0.80 0.88"; // light blue-gray rule

    private final List<byte[]> objects = new ArrayList<>();
    private final List<Integer> offsets = new ArrayList<>();
    private int objCount = 0;
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    // Current page stream accumulator
    private final StringBuilder pageStream = new StringBuilder();
    private float cursorY;
    private final List<Integer> pageContentIds = new ArrayList<>();
    private final List<Integer> pageIds = new ArrayList<>();

    public byte[] generate(ResumeData data) throws IOException {
        startNewPage();
        renderResume(data);
        finalizePage();
        return buildPdf();
    }

    // ===================== LAYOUT =====================

    private void renderResume(ResumeData data) {
        drawHeader(data);
        if (notEmpty(data.getSummary())) drawSection("PROFESSIONAL SUMMARY", () -> drawSummary(data.getSummary()));
        if (notEmpty(data.getExperience())) drawSection("EXPERIENCE", () -> drawExperiences(data.getExperience()));
        if (notEmpty(data.getEducation())) drawSection("EDUCATION", () -> drawEducations(data.getEducation()));
        if (notEmpty(data.getSkills())) drawSection("SKILLS", () -> drawSkills(data.getSkills()));
        if (notEmpty(data.getProjects())) drawSection("PROJECTS", () -> drawProjects(data.getProjects()));
        if (notEmpty(data.getCertifications())) drawSection("CERTIFICATIONS", () -> drawCertifications(data.getCertifications()));
    }

    private void drawHeader(ResumeData data) {
        // Full-width navy header band
        float bandHeight = 90f;
        float bandY = PAGE_HEIGHT - MARGIN_TOP - bandHeight;
        appendRect(0, bandY, PAGE_WIDTH, bandHeight, COLOR_PRIMARY, true);

        // Name
        float nameY = bandY + bandHeight - 30f;
        appendText(safe(data.getFullName()), MARGIN_LEFT, nameY, 24f, FONT_BOLD, COLOR_WHITE);

        // Title bar accent line
        float lineY = bandY + bandHeight - 38f;
        appendLine(MARGIN_LEFT, lineY, PAGE_WIDTH - MARGIN_RIGHT, lineY, 1f, COLOR_ACCENT);

        // Contact info row
        float contactY = bandY + 18f;
        List<String> contactParts = new ArrayList<>();
        if (notEmpty(data.getEmail())) contactParts.add(data.getEmail());
        if (notEmpty(data.getPhone())) contactParts.add(data.getPhone());
        if (notEmpty(data.getLocation())) contactParts.add(data.getLocation());
        if (notEmpty(data.getLinkedin())) contactParts.add(data.getLinkedin());
        if (notEmpty(data.getWebsite())) contactParts.add(data.getWebsite());
        String contactLine = String.join("  •  ", contactParts);
        appendText(contactLine, MARGIN_LEFT, contactY, 8f, FONT_REGULAR, COLOR_WHITE);

        cursorY = bandY - 15f;
    }

    private void drawSection(String title, Runnable content) {
        checkPageBreak(28f);

        // Section title
        float titleY = cursorY;
        appendText(title, MARGIN_LEFT, titleY, 9f, FONT_BOLD, COLOR_ACCENT);

        // Rule under title
        float ruleY = titleY - 4f;
        appendLine(MARGIN_LEFT, ruleY, MARGIN_LEFT + CONTENT_WIDTH, ruleY, 0.75f, COLOR_ACCENT);

        cursorY = ruleY - 10f;
        content.run();
        cursorY -= 6f;
    }

    private void drawSummary(String summary) {
        List<String> lines = wrapText(summary, CONTENT_WIDTH, 9.5f);
        for (String line : lines) {
            checkPageBreak(12f);
            appendText(line, MARGIN_LEFT, cursorY, 9.5f, FONT_REGULAR, COLOR_TEXT);
            cursorY -= 13f;
        }
    }

    private void drawExperiences(List<ResumeData.Experience> experiences) {
        for (ResumeData.Experience exp : experiences) {
            checkPageBreak(30f);

            // Job title (bold)
            appendText(safe(exp.getTitle()), MARGIN_LEFT, cursorY, 10.5f, FONT_BOLD, COLOR_TEXT);

            // Company + date on same line (right-aligned date)
            String company = safe(exp.getCompany());
            if (notEmpty(exp.getLocation())) company += " · " + exp.getLocation();
            String dateRange = formatDateRange(exp.getStartDate(), exp.getEndDate());

            cursorY -= 13f;
            appendText(company, MARGIN_LEFT, cursorY, 9f, FONT_REGULAR, COLOR_ACCENT);
            appendTextRight(dateRange, PAGE_WIDTH - MARGIN_RIGHT, cursorY, 8.5f, FONT_REGULAR, COLOR_LIGHT);

            cursorY -= 12f;

            if (exp.getBullets() != null) {
                for (String bullet : exp.getBullets()) {
                    List<String> lines = wrapText(bullet, CONTENT_WIDTH - 12f, 9f);
                    for (int i = 0; i < lines.size(); i++) {
                        checkPageBreak(12f);
                        if (i == 0) {
                            appendText("•", MARGIN_LEFT + 2f, cursorY, 9f, FONT_BOLD, COLOR_ACCENT);
                            appendText(lines.get(i), MARGIN_LEFT + 12f, cursorY, 9f, FONT_REGULAR, COLOR_TEXT);
                        } else {
                            appendText(lines.get(i), MARGIN_LEFT + 12f, cursorY, 9f, FONT_REGULAR, COLOR_TEXT);
                        }
                        cursorY -= 12f;
                    }
                }
            }
            cursorY -= 5f;
        }
    }

    private void drawEducations(List<ResumeData.Education> educations) {
        for (ResumeData.Education edu : educations) {
            checkPageBreak(30f);
            appendText(safe(edu.getDegree()), MARGIN_LEFT, cursorY, 10.5f, FONT_BOLD, COLOR_TEXT);
            cursorY -= 13f;

            String school = safe(edu.getSchool());
            if (notEmpty(edu.getLocation())) school += " · " + edu.getLocation();
            appendText(school, MARGIN_LEFT, cursorY, 9f, FONT_REGULAR, COLOR_ACCENT);

            String yearGpa = safe(edu.getGraduationYear());
            if (notEmpty(edu.getGpa())) yearGpa += "  GPA: " + edu.getGpa();
            appendTextRight(yearGpa, PAGE_WIDTH - MARGIN_RIGHT, cursorY, 8.5f, FONT_REGULAR, COLOR_LIGHT);

            cursorY -= 14f;
        }
    }

    private void drawSkills(List<String> skills) {
        // Render skills as pill-shaped tags
        float x = MARGIN_LEFT;
        float pillH = 14f;
        float pillPad = 8f;
        float spacing = 6f;

        cursorY -= 2f;
        for (String skill : skills) {
            float textW = estimateTextWidth(skill, 8.5f);
            float pillW = textW + pillPad * 2;

            if (x + pillW > PAGE_WIDTH - MARGIN_RIGHT) {
                x = MARGIN_LEFT;
                cursorY -= (pillH + spacing);
                checkPageBreak(pillH + spacing);
            }

            // Pill background
            appendRoundedRect(x, cursorY - 2f, pillW, pillH, 4f, "0.90 0.93 0.97", true);
            // Pill border
            appendRoundedRect(x, cursorY - 2f, pillW, pillH, 4f, COLOR_ACCENT, false);
            // Skill text
            appendText(skill, x + pillPad, cursorY + 3f, 8.5f, FONT_REGULAR, COLOR_PRIMARY);

            x += pillW + spacing;
        }
        cursorY -= (pillH + spacing);
    }

    private void drawProjects(List<ResumeData.Project> projects) {
        for (ResumeData.Project proj : projects) {
            checkPageBreak(25f);

            // Project name
            appendText(safe(proj.getName()), MARGIN_LEFT, cursorY, 10f, FONT_BOLD, COLOR_TEXT);
            if (notEmpty(proj.getLink())) {
                appendTextRight(proj.getLink(), PAGE_WIDTH - MARGIN_RIGHT, cursorY, 8f, FONT_REGULAR, COLOR_ACCENT);
            }
            cursorY -= 12f;

            if (notEmpty(proj.getTechStack())) {
                appendText("Stack: " + proj.getTechStack(), MARGIN_LEFT, cursorY, 8.5f, FONT_REGULAR, COLOR_LIGHT);
                cursorY -= 12f;
            }

            if (notEmpty(proj.getDescription())) {
                List<String> lines = wrapText(proj.getDescription(), CONTENT_WIDTH - 12f, 9f);
                for (String line : lines) {
                    checkPageBreak(12f);
                    appendText(line, MARGIN_LEFT + 10f, cursorY, 9f, FONT_REGULAR, COLOR_TEXT);
                    cursorY -= 12f;
                }
            }
            cursorY -= 5f;
        }
    }

    private void drawCertifications(List<String> certs) {
        for (String cert : certs) {
            checkPageBreak(14f);
            appendText("•", MARGIN_LEFT + 2f, cursorY, 9f, FONT_BOLD, COLOR_ACCENT);
            appendText(cert, MARGIN_LEFT + 12f, cursorY, 9.5f, FONT_REGULAR, COLOR_TEXT);
            cursorY -= 13f;
        }
    }

    // ===================== PDF STREAM HELPERS =====================

    private void appendText(String text, float x, float y, float size, String font, String color) {
        String safeText = pdfEscape(text);
        pageStream.append(String.format(
                "BT\n/%s %.2f Tf\n%.2f %.2f %.2f rg\n%.2f %.2f Td\n(%s) Tj\nET\n",
                font.equals(FONT_BOLD) ? "F2" : "F1",
                size, parseR(color), parseG(color), parseB(color),
                x, y, safeText
        ));
    }

    private void appendTextRight(String text, float rightX, float y, float size, String font, String color) {
        float textW = estimateTextWidth(text, size);
        appendText(text, rightX - textW, y, size, font, color);
    }

    private void appendRect(float x, float y, float w, float h, String color, boolean fill) {
        pageStream.append(String.format(
                "%.2f %.2f %.2f %s\n%.2f %.2f %.2f %.2f %s\n",
                parseR(color), parseG(color), parseB(color), fill ? "rg" : "RG",
                x, y, w, h, fill ? "f" : "s"
        ));
    }

    private void appendRoundedRect(float x, float y, float w, float h, float r, String color, boolean fill) {
        // Approximate rounded rect with Bezier curves
        float k = 0.5523f * r;
        pageStream.append(String.format("%.2f %.2f %.2f %s\n", parseR(color), parseG(color), parseB(color), fill ? "rg" : "RG"));
        pageStream.append(String.format("%.2f %.2f m\n", x + r, y));
        pageStream.append(String.format("%.2f %.2f l\n", x + w - r, y));
        pageStream.append(String.format("%.2f %.2f %.2f %.2f %.2f %.2f c\n", x+w-r+k, y, x+w, y+r-k, x+w, y+r));
        pageStream.append(String.format("%.2f %.2f l\n", x + w, y + h - r));
        pageStream.append(String.format("%.2f %.2f %.2f %.2f %.2f %.2f c\n", x+w, y+h-r+k, x+w-r+k, y+h, x+w-r, y+h));
        pageStream.append(String.format("%.2f %.2f l\n", x + r, y + h));
        pageStream.append(String.format("%.2f %.2f %.2f %.2f %.2f %.2f c\n", x+r-k, y+h, x, y+h-r+k, x, y+h-r));
        pageStream.append(String.format("%.2f %.2f l\n", x, y + r));
        pageStream.append(String.format("%.2f %.2f %.2f %.2f %.2f %.2f c\n", x, y+r-k, x+r-k, y, x+r, y));
        pageStream.append(fill ? "f\n" : "s\n");
    }

    private void appendLine(float x1, float y1, float x2, float y2, float width, String color) {
        pageStream.append(String.format(
                "%.2f w\n%.2f %.2f %.2f RG\n%.2f %.2f m %.2f %.2f l S\n",
                width, parseR(color), parseG(color), parseB(color), x1, y1, x2, y2
        ));
    }

    // ===================== PAGE MANAGEMENT =====================

    private void checkPageBreak(float needed) {
        if (cursorY - needed < MARGIN_BOTTOM) {
            finalizePage();
            startNewPage();
        }
    }

    private void startNewPage() {
        pageStream.setLength(0);
        cursorY = PAGE_HEIGHT - MARGIN_TOP - 5f;
    }

    private void finalizePage() {
        byte[] streamBytes = pageStream.toString().getBytes();
        int streamId = addObject(
                "<<\n/Length " + streamBytes.length + "\n>>\nstream\n",
                streamBytes,
                "\nendstream"
        );
        pageContentIds.add(streamId);

        int pageId = reserveObjectId();
        pageIds.add(pageId);
    }

    // ===================== PDF BUILDER =====================

    private byte[] buildPdf() throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();

        // Header
        writeStr(pdf, "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");

        // --- Write all pre-queued objects ---
        List<byte[]> allObjects = new ArrayList<>(objects);
        List<Integer> allOffsets = new ArrayList<>(offsets);

        // We need to write: catalog (1), pages (2), font1 (3), font2 (4), then page content streams + page dicts
        // Let's build all objects fresh with proper offsets

        pdf.reset();
        writeStr(pdf, "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");

        Map<Integer, Integer> xrefOffsets = new LinkedHashMap<>();

        // Object 1: Catalog (forward ref to pages obj=2)
        xrefOffsets.put(1, pdf.size());
        writeStr(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // Objects 3,4: Fonts
        xrefOffsets.put(3, pdf.size());
        writeStr(pdf, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        xrefOffsets.put(4, pdf.size());
        writeStr(pdf, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        // Build page content streams and page dicts
        // Page content streams start at obj 5
        int numPages = pageContentIds.size();
        int contentBaseObj = 5;
        int pageDictBaseObj = contentBaseObj + numPages;

        // Rebuild content streams from stored data
        for (int i = 0; i < allObjects.size(); i++) {
            int objNum = contentBaseObj + i;
            xrefOffsets.put(objNum, pdf.size());
            pdf.write(allObjects.get(i));
        }

        // Page dict objects
        for (int i = 0; i < numPages; i++) {
            int contentObjNum = contentBaseObj + i;
            int pageDictObjNum = pageDictBaseObj + i;
            xrefOffsets.put(pageDictObjNum, pdf.size());
            writeStr(pdf, pageDictObjNum + " 0 obj\n" +
                    "<< /Type /Page\n" +
                    "/Parent 2 0 R\n" +
                    "/MediaBox [0 0 " + (int)PAGE_WIDTH + " " + (int)PAGE_HEIGHT + "]\n" +
                    "/Contents " + contentObjNum + " 0 R\n" +
                    "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >>\n" +
                    ">>\nendobj\n");
        }

        // Object 2: Pages dict
        xrefOffsets.put(2, pdf.size());
        StringBuilder kidsArr = new StringBuilder("[");
        for (int i = 0; i < numPages; i++) {
            if (i > 0) kidsArr.append(" ");
            kidsArr.append((pageDictBaseObj + i)).append(" 0 R");
        }
        kidsArr.append("]");
        writeStr(pdf, "2 0 obj\n<< /Type /Pages /Kids " + kidsArr + " /Count " + numPages + " >>\nendobj\n");

        // Cross-reference table
        int xrefOffset = pdf.size();
        int totalObjs = 2 + 2 + numPages * 2 + 1; // rough upper bound
        // Collect all obj ids and sort
        List<Integer> sortedIds = new ArrayList<>(xrefOffsets.keySet());
        Collections.sort(sortedIds);
        int maxId = sortedIds.get(sortedIds.size() - 1);

        writeStr(pdf, "xref\n0 " + (maxId + 1) + "\n");
        writeStr(pdf, "0000000000 65535 f \n");
        for (int id = 1; id <= maxId; id++) {
            if (xrefOffsets.containsKey(id)) {
                writeStr(pdf, String.format("%010d 00000 n \n", xrefOffsets.get(id)));
            } else {
                writeStr(pdf, "0000000000 65535 f \n");
            }
        }

        writeStr(pdf, "trailer\n<< /Size " + (maxId + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n");

        return pdf.toByteArray();
    }

    private int reserveObjectId() {
        return ++objCount + 4; // offset past catalog, pages, fonts
    }

    private int addObject(String header, byte[] content, String footer) {
        int id = objCount++ + 5;
        ByteArrayOutputStream obj = new ByteArrayOutputStream();
        try {
            writeStr(obj, id + " 0 obj\n" + header);
            obj.write(content);
            writeStr(obj, footer + "\nendobj\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        objects.add(obj.toByteArray());
        return id;
    }

    private void writeStr(OutputStream os, String s) throws IOException {
        os.write(s.getBytes("ISO-8859-1"));
    }

    // ===================== UTILITIES =====================

    private String pdfEscape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replace("\r", "")
                .replace("\n", " ");
    }

    private List<String> wrapText(String text, float maxWidth, float fontSize) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) return lines;
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (estimateTextWidth(test, fontSize) > maxWidth && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    /** Approximate character width for Helvetica */
    private float estimateTextWidth(String text, float fontSize) {
        if (text == null) return 0;
        // Average character width ratio for Helvetica ≈ 0.52 per unit
        return text.length() * fontSize * 0.52f;
    }

    private String formatDateRange(String start, String end) {
        String s = notEmpty(start) ? start : "";
        String e = (notEmpty(end) && !end.equalsIgnoreCase("present") && !end.equalsIgnoreCase("current"))
                ? end : "Present";
        if (s.isEmpty()) return e;
        return s + " – " + e;
    }

    private String safe(String s) { return s != null ? s : ""; }
    private boolean notEmpty(String s) { return s != null && !s.trim().isEmpty(); }
    private boolean notEmpty(List<?> l) { return l != null && !l.isEmpty(); }

    private float parseR(String rgb) { return Float.parseFloat(rgb.split(" ")[0]); }
    private float parseG(String rgb) { return Float.parseFloat(rgb.split(" ")[1]); }
    private float parseB(String rgb) { return Float.parseFloat(rgb.split(" ")[2]); }
}
