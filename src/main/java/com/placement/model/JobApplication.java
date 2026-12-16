package com.placement.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"student_id","job_id"}))
public class JobApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="student_id") private Student student;
 @ManyToOne(optional=false) @JoinColumn(name="job_id") private Job job;
 @Enumerated(EnumType.STRING) private ApplicationStatus status=ApplicationStatus.APPLIED;
 private LocalDateTime appliedAt=LocalDateTime.now();
 public Long getId(){return id;} public Student getStudent(){return student;} public void setStudent(Student v){student=v;}
 public Job getJob(){return job;} public void setJob(Job v){job=v;} public ApplicationStatus getStatus(){return status;} public void setStatus(ApplicationStatus v){status=v;}
 public LocalDateTime getAppliedAt(){return appliedAt;}
}
