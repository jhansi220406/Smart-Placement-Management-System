
package com.placement.resume;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.placement.resume.model.ResumeAnalysis;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeService resumeService;
    private final GeminiAIService geminiAIService;
    private final ResumeAnalysisStorageService storageService;

    public ResumeController(
            ResumeService resumeService,
            GeminiAIService geminiAIService,
            ResumeAnalysisStorageService storageService) {

        this.resumeService = resumeService;
        this.geminiAIService = geminiAIService;
        this.storageService = storageService;
    }

    // 1. Upload and analyze resume
    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            HttpSession session) throws IOException {

        String studentEmail =
                (String) session.getAttribute("studentEmail");

        String studentRole =
                (String) session.getAttribute("studentRole");

        if (studentEmail == null || !"STUDENT".equals(studentRole)) {
            return ResponseEntity.status(401)
                    .body("Please login as a student first.");
        }

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please upload a resume.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                    .body("File size must be less than 5 MB.");
        }

        if (file.getOriginalFilename() == null ||
                !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest()
                    .body("Only PDF files are allowed.");
        }

        // Extract PDF text
        String extractedText = resumeService.extractText(file);

        if (extractedText.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("No readable text found in this PDF.");
        }

        // Analyze using Gemini AI
        String analysis = geminiAIService.analyzeResume(extractedText);

        // Save analysis in MySQL
        ResumeAnalysis savedAnalysis = storageService.saveAnalysis(
                studentEmail,
                file.getOriginalFilename(),
                analysis
        );

        return ResponseEntity.ok(Map.of(
                "message", "Resume analyzed and saved successfully!",
                "analysisId", savedAnalysis.getId(),
                "fileName", savedAnalysis.getFileName(),
                "analysis", savedAnalysis.getAnalysisResult(),
                "analyzedAt", savedAnalysis.getAnalyzedAt()
        ));
    }

    // 2. Retrieve previous resume analyses
    @GetMapping("/history")
    public ResponseEntity<?> getResumeHistory(HttpSession session) {

        String studentEmail =
                (String) session.getAttribute("studentEmail");

        String studentRole =
                (String) session.getAttribute("studentRole");

        if (studentEmail == null || !"STUDENT".equals(studentRole)) {
            return ResponseEntity.status(401)
                    .body("Please login as a student first.");
        }

        List<ResumeAnalysis> analyses =
                storageService.getStudentAnalyses(studentEmail);

        List<Map<String, Object>> history = analyses.stream()
                .map(a -> Map.<String, Object>of(
                        "id", a.getId(),
                        "fileName", a.getFileName(),
                        "analysis", a.getAnalysisResult(),
                        "analyzedAt", a.getAnalyzedAt()
                ))
                .toList();

        return ResponseEntity.ok(history);
    }
}
