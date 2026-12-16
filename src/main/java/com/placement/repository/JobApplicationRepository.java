package com.placement.repository;
import com.placement.model.JobApplication;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface JobApplicationRepository extends JpaRepository<JobApplication,Long> {
 boolean existsByStudentIdAndJobId(Long studentId,Long jobId);
 List<JobApplication> findByStudentId(Long studentId);
 List<JobApplication> findByJobId(Long jobId);
}
