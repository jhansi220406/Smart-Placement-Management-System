package com.placement.controller;
import com.placement.model.*;
import com.placement.repository.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api")
public class PublicController {
 private final JobRepository jobs; private final CompanyRepository companies;
 public PublicController(JobRepository j,CompanyRepository c){jobs=j;companies=c;}
 @GetMapping("/jobs") public List<Job> jobs(){return jobs.findAll();}
 @GetMapping("/companies") public List<Company> companies(){return companies.findAll();}
}
