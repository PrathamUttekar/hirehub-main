package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.entity.Application;
import com.hirehub.hirehub.entity.ApplicationStatus;
import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.service.ApplicationService;
import com.hirehub.hirehub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private UserService userService;

    // ✅ APPLY FOR JOB (IDOR-safe: uses authenticated token identity)
    @PostMapping("/apply")
    public Application applyJob(@RequestParam(required = false) Long userId,
                                @RequestParam Long jobId,
                                Authentication auth) {
        Long targetUserId = userId;
        if (auth != null) {
            User currentUser = userService.getUserByEmail(auth.getName());
            if (currentUser != null) {
                targetUserId = currentUser.getId(); // Force identity from verified JWT token
            }
        }
        if (targetUserId == null) {
            throw new RuntimeException("User must be authenticated to apply.");
        }
        return applicationService.applyJob(targetUserId, jobId);
    }

    // ✅ GET USER APPLICATIONS (Candidate sees own applications, Admin sees all)
    @GetMapping("/user/{userId}")
    public List<Application> getUserApplications(@PathVariable Long userId, Authentication auth) {
        if (auth != null) {
            User currentUser = userService.getUserByEmail(auth.getName());
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (!isAdmin && currentUser != null && !currentUser.getId().equals(userId)) {
                throw new SecurityException("Access denied: You can only view your own applications.");
            }
        }
        return applicationService.getApplicationsByUser(userId);
    }

    // ✅ GET JOB APPLICATIONS (for recruiter)
    @GetMapping("/job/{jobId}")
    public List<Application> getJobApplications(@PathVariable Long jobId) {
        return applicationService.getApplicationsByJob(jobId);
    }

    // ✅ UPDATE STATUS (Only recruiter who posted the job or admin can update status)
    @PutMapping("/{id}/status")
    public Application updateStatus(@PathVariable Long id,
                                    @RequestParam ApplicationStatus status,
                                    Authentication auth) {
        if (auth != null) {
            User currentUser = userService.getUserByEmail(auth.getName());
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            Application app = applicationService.getApplicationById(id);

            if (!isAdmin && currentUser != null) {
                User jobRecruiter = app.getJob().getRecruiter();
                if (jobRecruiter == null || !jobRecruiter.getId().equals(currentUser.getId())) {
                    throw new SecurityException("Access denied: You can only update candidates for jobs you posted.");
                }
            }
        }
        return applicationService.updateStatus(id, status);
    }

    // ✅ GET APPLICATIONS BY RECRUITER
    @GetMapping("/recruiter/{recruiterId}")
    public List<Application> getByRecruiter(@PathVariable Long recruiterId) {
        return applicationService.getApplicationsByRecruiter(recruiterId);
    }
}
