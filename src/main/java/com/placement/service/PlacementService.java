package com.placement.service;

import com.placement.dto.*;
import com.placement.model.*;
import com.placement.repository.*;

import java.time.LocalDate;
import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PlacementService {

    private final StudentRepository students;
    private final CompanyRepository companies;
    private final JobRepository jobs;
    private final JobApplicationRepository applications;

    public PlacementService(
            StudentRepository s,
            CompanyRepository c,
            JobRepository j,
            JobApplicationRepository a) {

        students = s;
        companies = c;
        jobs = j;
        applications = a;
    }

    // STUDENT REGISTRATION
    public Student register(
            RegisterRequest r,
            org.springframework.security.crypto.password.PasswordEncoder encoder) {

        if (students.existsByEmail(r.email()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already registered");

        if (r.role() == Role.STUDENT &&
                (r.branch() == null || r.cgpa() == null ||
                        r.graduationYear() == null))
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student branch, CGPA and graduation year are required");

        Student s = new Student();

        s.setFullName(r.fullName());
        s.setEmail(r.email().toLowerCase());
        s.setPassword(encoder.encode(r.password()));
        s.setRole(r.role());

        s.setBranch(r.branch());
        s.setCgpa(r.cgpa());
        s.setActiveBacklogs(
                r.activeBacklogs() == null ? 0 : r.activeBacklogs());
        s.setGraduationYear(r.graduationYear());

        return students.save(s);
    }

    // STUDENT LOGIN
    public Student login(
            loginRequest r,
            org.springframework.security.crypto.password.PasswordEncoder encoder) {

        Student s = students.findByEmail(
                r.email().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"));

        if (!encoder.matches(r.password(), s.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password");
        }

        return s;
    }

    // ADD COMPANY
    public Company addCompany(CompanyRequest r) {

        Company c = new Company();
        c.setName(r.name());
        c.setWebsite(r.website());
        c.setDescription(r.description());

        return companies.save(c);
    }

    // ADD JOB
    public Job addJob(JobRequest r) {

        Company c = companies.findById(r.companyId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Company not found"));

        Job j = new Job();

        j.setTitle(r.title());
        j.setCompany(c);
        j.setMinimumCgpa(r.minimumCgpa());
        j.setMaximumBacklogs(r.maximumBacklogs());
        j.setEligibleBranches(r.eligibleBranches());
        j.setGraduationYear(r.graduationYear());
        j.setApplicationDeadline(r.applicationDeadline());
        j.setDescription(r.description());

        return jobs.save(j);
    }

    // GET ALL JOBS
    public List<Job> allJobs() {
        return jobs.findAll();
    }

    // GET ALL COMPANIES
    public List<Company> allCompanies() {
        return companies.findAll();
    }

    // CHECK STUDENT ELIGIBILITY
    public boolean eligible(Student s, Job j) {

        if (s.getCgpa() == null ||
                s.getBranch() == null ||
                s.getGraduationYear() == null)
            return false;

        boolean branch = Arrays.stream(
                j.getEligibleBranches().split(","))
                .map(String::trim)
                .anyMatch(b -> b.equalsIgnoreCase(s.getBranch()));

        return s.getCgpa() >= j.getMinimumCgpa()
                && (s.getActiveBacklogs() == null ? 0 : s.getActiveBacklogs())
                        <= j.getMaximumBacklogs()
                && s.getGraduationYear().equals(j.getGraduationYear())
                && branch;
    }

    // APPLY FOR JOB
    @Transactional
    public JobApplication apply(String email, Long jobId) {

        Student s = students.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));

        Job j = jobs.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found"));

        if (!eligible(s, j))
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "You are not eligible");

        if (j.getApplicationDeadline() != null &&
                j.getApplicationDeadline().isBefore(LocalDate.now()))
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Deadline passed");

        if (applications.existsByStudentIdAndJobId(s.getId(), jobId))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Already applied");

        JobApplication a = new JobApplication();
        a.setStudent(s);
        a.setJob(j);

        return applications.save(a);
    }

    // GET STUDENT APPLICATIONS
    public List<JobApplication> myApplications(String email) {

        Student s = students.findByEmail(email)
                .orElseThrow();

        return applications.findByStudentId(s.getId());
    }

    // GET APPLICATIONS FOR A JOB
    public List<JobApplication> applicationsForJob(Long id) {
        return applications.findByJobId(id);
    }

    // UPDATE APPLICATION STATUS
    public JobApplication updateStatus(
            Long id, ApplicationStatus status) {

        JobApplication a = applications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Application not found"));

        a.setStatus(status);

        return applications.save(a);
    }
}
