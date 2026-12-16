
package com.placement.controller;

import com.placement.model.*;
import com.placement.repository.*;
import com.placement.service.PlacementService;

import jakarta.servlet.http.HttpSession;
import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final PlacementService service;
    private final JobRepository jobs;
    private final StudentRepository students;

    public StudentController(
            PlacementService service,
            JobRepository jobs,
            StudentRepository students) {
        this.service = service;
        this.jobs = jobs;
        this.students = students;
    }

    private String getStudentEmail(HttpSession session) {
        if (session == null ||
            session.getAttribute("studentEmail") == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Please login first");
        }

        return (String) session.getAttribute("studentEmail");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile(HttpSession session) {
        String email = getStudentEmail(session);

        Student s = students.findByEmail(email).orElseThrow();

        return Map.of(
            "id", s.getId(),
            "fullName", s.getFullName(),
            "email", s.getEmail(),
            "branch", s.getBranch() == null ? "" : s.getBranch(),
            "cgpa", s.getCgpa() == null ? 0.0 : s.getCgpa(),
            "activeBacklogs",
                s.getActiveBacklogs() == null ? 0 : s.getActiveBacklogs(),
            "graduationYear",
                s.getGraduationYear() == null ? 0 : s.getGraduationYear()
        );
    }

    @GetMapping("/jobs")
    public List<Map<String, Object>> eligibleJobs(HttpSession session) {
        String email = getStudentEmail(session);

        Student student = students.findByEmail(email).orElseThrow();

        return jobs.findAll().stream().map(j -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("job", j);
            m.put("eligible", service.eligible(student, j));
            return m;
        }).toList();
    }

    @PostMapping("/jobs/{jobId}/apply")
    public JobApplication apply(
            @PathVariable Long jobId,
            HttpSession session) {

        return service.apply(getStudentEmail(session), jobId);
    }

    @GetMapping("/applications")
    public List<JobApplication> mine(HttpSession session) {
        return service.myApplications(getStudentEmail(session));
    }
}
