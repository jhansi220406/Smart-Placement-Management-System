package com.placement.controller;
import com.placement.dto.StatusRequest;
import com.placement.model.JobApplication;
import com.placement.service.PlacementService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/recruiter")
public class RecruiterController {
 private final PlacementService service;
 public RecruiterController(PlacementService s){service=s;}
 @GetMapping("/jobs/{jobId}/applications") public List<JobApplication> applications(@PathVariable Long jobId){return service.applicationsForJob(jobId);}
 @PutMapping("/applications/{id}/status") public JobApplication status(@PathVariable Long id,@Valid @RequestBody StatusRequest r){return service.updateStatus(id,r.status());}
}
