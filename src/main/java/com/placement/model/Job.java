package com.placement.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
public class Job {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @ManyToOne(optional=false) private Company company;
 private Double minimumCgpa; private Integer maximumBacklogs;
 // Example: "CSE,IT,ECE"
 private String eligibleBranches; private Integer graduationYear;
 private LocalDate applicationDeadline; private String description;
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public Company getCompany(){return company;} public void setCompany(Company v){company=v;}
 public Double getMinimumCgpa(){return minimumCgpa;} public void setMinimumCgpa(Double v){minimumCgpa=v;}
 public Integer getMaximumBacklogs(){return maximumBacklogs;} public void setMaximumBacklogs(Integer v){maximumBacklogs=v;}
 public String getEligibleBranches(){return eligibleBranches;} public void setEligibleBranches(String v){eligibleBranches=v;}
 public Integer getGraduationYear(){return graduationYear;} public void setGraduationYear(Integer v){graduationYear=v;}
 public LocalDate getApplicationDeadline(){return applicationDeadline;} public void setApplicationDeadline(LocalDate v){applicationDeadline=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
}
