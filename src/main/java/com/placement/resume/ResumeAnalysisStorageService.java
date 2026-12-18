
package com.placement.resume;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.model.Student;
import com.placement.repository.StudentRepository;
import com.placement.resume.model.ResumeAnalysis;
import com.placement.resume.repository.ResumeAnalysisRepository;

@Service
public class ResumeAnalysisStorageService {

    private final StudentRepository studentRepository;
    private final ResumeAnalysisRepository analysisRepository;

    public ResumeAnalysisStorageService(
            StudentRepository studentRepository,
            ResumeAnalysisRepository analysisRepository) {

        this.studentRepository = studentRepository;
        this.analysisRepository = analysisRepository;
    }

    // Save new resume analysis
    @Transactional
    public ResumeAnalysis saveAnalysis(
            String studentEmail,
            String fileName,
            String analysisResult) {

        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() ->
                    new RuntimeException("Student not found"));

        ResumeAnalysis analysis = new ResumeAnalysis();

        analysis.setStudent(student);
        analysis.setFileName(fileName);
        analysis.setAnalysisResult(analysisResult);
        analysis.setAnalyzedAt(LocalDateTime.now());

        return analysisRepository.save(analysis);
    }

    // Retrieve previous analyses of a student
    @Transactional(readOnly = true)
    public List<ResumeAnalysis> getStudentAnalyses(String studentEmail) {

        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() ->
                    new RuntimeException("Student not found"));

        return analysisRepository
                .findByStudentIdOrderByAnalyzedAtDesc(student.getId());
    }
}
