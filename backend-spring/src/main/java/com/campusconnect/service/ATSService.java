package com.campusconnect.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ATS (Applicant Tracking System) Service - Resume Parser.
 * 
 * As per PRD Section 4, Module C: ATS Lite
 * - Converts PDF resume to text
 * - Matches keywords from job description
 * - Returns score 0-100
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ATSService {
    
    private final HttpClient httpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();
    
    /**
     * Calculate ATS score by matching resume keywords with job description.
     */
    public ATSResult calculateATSScore(String resumeUrl, String jobDescription) {
        try {
            // Extract text from PDF resume
            String resumeText = extractTextFromPDF(resumeUrl);
            if (resumeText == null || resumeText.isBlank()) {
                log.warn("Could not extract text from resume: {}", resumeUrl);
                return new ATSResult(0, List.of());
            }
            
            // Extract keywords from job description
            Set<String> keywords = extractKeywords(jobDescription);
            if (keywords.isEmpty()) {
                return new ATSResult(50, List.of()); // Default score if no keywords
            }
            
            // Match keywords
            List<String> matchedKeywords = new ArrayList<>();
            String resumeLower = resumeText.toLowerCase();
            
            for (String keyword : keywords) {
                if (resumeLower.contains(keyword.toLowerCase())) {
                    matchedKeywords.add(keyword);
                }
            }
            
            // Calculate score (0-100)
            int score = (int) ((double) matchedKeywords.size() / keywords.size() * 100);
            
            log.info("ATS Score calculated: {} (matched {}/{} keywords)", score, matchedKeywords.size(), keywords.size());
            return new ATSResult(score, matchedKeywords);
            
        } catch (Exception e) {
            log.error("Error calculating ATS score: {}", e.getMessage());
            return new ATSResult(0, List.of());
        }
    }
    
    /**
     * Extract text from PDF file using Apache PDFBox 3.x
     */
    private String extractTextFromPDF(String pdfUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(pdfUrl))
                .GET()
                .build();
            
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            
            if (response.statusCode() != 200) {
                log.warn("Failed to download PDF: HTTP {}", response.statusCode());
                return null;
            }
            
            try (InputStream is = response.body();
                 PDDocument document = Loader.loadPDF(is.readAllBytes())) {
                
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(document);
            }
            
        } catch (IOException | InterruptedException e) {
            log.error("Error extracting PDF text: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Extract relevant keywords from job description.
     * Focuses on technical skills, tools, and requirements.
     */
    private Set<String> extractKeywords(String jobDescription) {
        Set<String> keywords = new HashSet<>();
        String text = jobDescription.toLowerCase();
        
        // Common technical skills to look for
        List<String> techKeywords = Arrays.asList(
            "java", "python", "javascript", "typescript", "react", "angular", "vue",
            "spring", "spring boot", "node.js", "express", "django", "flask",
            "sql", "mysql", "postgresql", "mongodb", "redis", "elasticsearch",
            "aws", "azure", "gcp", "docker", "kubernetes", "jenkins", "git",
            "rest", "api", "microservices", "agile", "scrum",
            "html", "css", "bootstrap", "tailwind",
            "machine learning", "data science", "ai", "deep learning",
            "c++", "c#", ".net", "golang", "rust", "scala", "kotlin",
            "linux", "unix", "shell", "bash",
            "testing", "junit", "selenium", "cypress",
            "communication", "teamwork", "leadership", "problem solving"
        );
        
        for (String keyword : techKeywords) {
            if (text.contains(keyword)) {
                keywords.add(keyword);
            }
        }
        
        // Extract words after "required:", "skills:", "qualifications:"
        Pattern pattern = Pattern.compile("(?:required|skills|qualifications|experience)[:\\s]+([^.]+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(jobDescription);
        while (matcher.find()) {
            String[] words = matcher.group(1).split("[,;\\s]+");
            for (String word : words) {
                word = word.trim().toLowerCase();
                if (word.length() > 2 && !isCommonWord(word)) {
                    keywords.add(word);
                }
            }
        }
        
        return keywords;
    }
    
    private boolean isCommonWord(String word) {
        Set<String> commonWords = Set.of(
            "the", "and", "or", "is", "are", "was", "were", "be", "been",
            "have", "has", "had", "do", "does", "did", "will", "would",
            "could", "should", "may", "might", "must", "can", "need",
            "with", "for", "from", "into", "onto", "upon", "about",
            "this", "that", "these", "those", "such", "only", "also",
            "very", "more", "most", "other", "some", "any", "all", "both"
        );
        return commonWords.contains(word);
    }
    
    public record ATSResult(int score, List<String> matchedKeywords) {}
}
