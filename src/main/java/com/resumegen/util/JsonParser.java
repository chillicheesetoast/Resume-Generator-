package com.resumegen.util;

import com.resumegen.model.ResumeData;

import java.util.*;
import java.util.regex.*;

/**
 * Lightweight JSON parser for ResumeData.
 * No external dependencies — pure Java.
 */
public class JsonParser {

    public static ResumeData parseResumeData(String json) {
        ResumeData data = new ResumeData();
        json = json.trim();

        data.setFullName(extractString(json, "fullName"));
        data.setEmail(extractString(json, "email"));
        data.setPhone(extractString(json, "phone"));
        data.setLocation(extractString(json, "location"));
        data.setLinkedin(extractString(json, "linkedin"));
        data.setWebsite(extractString(json, "website"));
        data.setSummary(extractString(json, "summary"));
        data.setSkills(extractStringArray(json, "skills"));
        data.setCertifications(extractStringArray(json, "certifications"));
        data.setExperience(parseExperiences(json));
        data.setEducation(parseEducations(json));
        data.setProjects(parseProjects(json));

        return data;
    }

    private static String extractString(String json, String key) {
        // Match "key": "value" with escaped chars
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return unescapeJson(m.group(1));
        }
        return "";
    }

    private static List<String> extractStringArray(String json, String key) {
        List<String> result = new ArrayList<>();
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[([^\\]]*)]");
        Matcher m = p.matcher(json);
        if (m.find()) {
            String arrayContent = m.group(1);
            Pattern strP = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
            Matcher strM = strP.matcher(arrayContent);
            while (strM.find()) {
                result.add(unescapeJson(strM.group(1)));
            }
        }
        return result;
    }

    private static List<ResumeData.Experience> parseExperiences(String json) {
        List<ResumeData.Experience> list = new ArrayList<>();
        List<String> blocks = extractArrayObjects(json, "experience");
        for (String block : blocks) {
            ResumeData.Experience exp = new ResumeData.Experience();
            exp.setTitle(extractString(block, "title"));
            exp.setCompany(extractString(block, "company"));
            exp.setLocation(extractString(block, "location"));
            exp.setStartDate(extractString(block, "startDate"));
            exp.setEndDate(extractString(block, "endDate"));
            exp.setBullets(extractStringArray(block, "bullets"));
            list.add(exp);
        }
        return list;
    }

    private static List<ResumeData.Education> parseEducations(String json) {
        List<ResumeData.Education> list = new ArrayList<>();
        List<String> blocks = extractArrayObjects(json, "education");
        for (String block : blocks) {
            ResumeData.Education edu = new ResumeData.Education();
            edu.setDegree(extractString(block, "degree"));
            edu.setSchool(extractString(block, "school"));
            edu.setLocation(extractString(block, "location"));
            edu.setGraduationYear(extractString(block, "graduationYear"));
            edu.setGpa(extractString(block, "gpa"));
            list.add(edu);
        }
        return list;
    }

    private static List<ResumeData.Project> parseProjects(String json) {
        List<ResumeData.Project> list = new ArrayList<>();
        List<String> blocks = extractArrayObjects(json, "projects");
        for (String block : blocks) {
            ResumeData.Project proj = new ResumeData.Project();
            proj.setName(extractString(block, "name"));
            proj.setDescription(extractString(block, "description"));
            proj.setTechStack(extractString(block, "techStack"));
            proj.setLink(extractString(block, "link"));
            list.add(proj);
        }
        return list;
    }

    /**
     * Extracts all JSON objects from a named array field.
     */
    private static List<String> extractArrayObjects(String json, String key) {
        List<String> results = new ArrayList<>();
        // Find the array start
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[");
        Matcher m = p.matcher(json);
        if (!m.find()) return results;

        int arrayStart = m.end();
        int depth = 1;
        int i = arrayStart;
        int objStart = -1;
        int objDepth = 0;

        while (i < json.length() && depth > 0) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) break;
            } else if (c == '{') {
                if (objDepth == 0) objStart = i;
                objDepth++;
            } else if (c == '}') {
                objDepth--;
                if (objDepth == 0 && objStart != -1) {
                    results.add(json.substring(objStart, i + 1));
                    objStart = -1;
                }
            } else if (c == '"') {
                // Skip string
                i++;
                while (i < json.length()) {
                    if (json.charAt(i) == '\\') i++; // skip escaped char
                    else if (json.charAt(i) == '"') break;
                    i++;
                }
            }
            i++;
        }
        return results;
    }

    private static String unescapeJson(String s) {
        return s.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\/", "/")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }
}
