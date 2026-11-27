package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.dto.JobRequest;
import com.hirehub.hirehub.entity.Job;
import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.service.JobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private com.hirehub.hirehub.service.UserService userService;

    // ✅ POST JOB — accepts validated DTO (plain IDs), resolved to entities in service layer
    @PostMapping
    public ResponseEntity<?> postJob(@Valid @RequestBody JobRequest req, org.springframework.security.core.Authentication auth) {
        if (auth != null) {
            User currentUser = userService.getUserByEmail(auth.getName());
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (!isAdmin && currentUser != null) {
                req.setRecruiterId(currentUser.getId()); // Enforce recruiter identity from token
            }
        }
        Job saved = jobService.postJob(req);
        return ResponseEntity.ok(saved);
    }

    // ✅ GET ALL JOBS (Supports optional pagination: ?page=0&size=10, sorted by latest)
    @GetMapping
    public ResponseEntity<?> getAllJobs(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        if (page != null && size != null) {
            return ResponseEntity.ok(jobService.getJobsPaginated(page, size));
        }
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    // ✅ GET JOB BY ID  ← NEW: needed by job-detail.html
    @GetMapping("/{id}")
    public ResponseEntity<?> getJobById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(jobService.getJobById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    // ✅ GET JOBS BY RECRUITER  ← NEW: needed by recruiter dashboard
    @GetMapping("/recruiter/{recruiterId}")
    public List<Job> getJobsByRecruiter(@PathVariable Long recruiterId) {
        return jobService.getJobsByRecruiterId(recruiterId);
    }

    // ✅ DELETE JOB (Recruiter who posted it, or Admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id, org.springframework.security.core.Authentication auth) {
        if (auth != null) {
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (!isAdmin) {
                com.hirehub.hirehub.entity.User currentUser = userService.getUserByEmail(auth.getName());
                Job job = jobService.getJobById(id);
                if (currentUser != null && (job.getRecruiter() == null || !job.getRecruiter().getId().equals(currentUser.getId()))) {
                    throw new SecurityException("Access denied: You can only delete jobs that you posted.");
                }
            }
        }
        jobService.deleteJob(id);
        return ResponseEntity.ok(Map.of("message", "Job deleted successfully"));
    }

    // ✅ SEARCH JOBS
    @GetMapping("/search")
    public List<Job> searchJobs(@RequestParam String keyword) {
        return jobService.searchJobs(keyword);
    }
}
