package com.placement.controller;
import com.placement.dto.*;
import com.placement.model.*;
import com.placement.service.PlacementService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin")
public class AdminController {
 private final PlacementService service;
 public AdminController(PlacementService s){service=s;}
 @PostMapping("/companies") public Company addCompany(@Valid @RequestBody CompanyRequest r){return service.addCompany(r);}
 @PostMapping("/jobs") public Job addJob(@Valid @RequestBody JobRequest r){return service.addJob(r);}
 @GetMapping("/jobs") public List<Job> jobs(){return service.allJobs();}
}
