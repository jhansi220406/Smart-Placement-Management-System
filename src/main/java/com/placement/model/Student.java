package com.placement.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name="students")
public class Student {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String fullName;
 @Column(nullable=false,unique=true) private String email;
 @JsonIgnore @Column(nullable=false) private String password;
 @Enumerated(EnumType.STRING) private Role role=Role.STUDENT;
 private String branch;
 private Double cgpa;
 private Integer activeBacklogs;
 private Integer graduationYear;
 private String resumeUrl;
 public Long getId(){return id;} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getPassword(){return password;} public void setPassword(String v){password=v;}
 public Role getRole(){return role;} public void setRole(Role v){role=v;} public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
 public Double getCgpa(){return cgpa;} public void setCgpa(Double v){cgpa=v;} public Integer getActiveBacklogs(){return activeBacklogs;} public void setActiveBacklogs(Integer v){activeBacklogs=v;}
 public Integer getGraduationYear(){return graduationYear;} public void setGraduationYear(Integer v){graduationYear=v;} public String getResumeUrl(){return resumeUrl;} public void setResumeUrl(String v){resumeUrl=v;}
}
