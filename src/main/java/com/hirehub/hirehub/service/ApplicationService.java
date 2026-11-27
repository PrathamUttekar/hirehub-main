package com.hirehub.hirehub.service;

import com.hirehub.hirehub.entity.*;
import com.hirehub.hirehub.repository.ApplicationRepository;
import com.hirehub.hirehub.repository.JobRepository;
import com.hirehub.hirehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private com.hirehub.hirehub.repository.ResumeRepository resumeRepository;

    public Application applyJob(Long userId, Long jobId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));

        // 🛡️ Duplicate Application Prevention
        if (applicationRepository.findByUserAndJob(user, job).isPresent()) {
            throw new RuntimeException("You have already applied for this job.");
        }

        // Attach candidate's latest resume snapshot if available
        List<Resume> resumes = resumeRepository.findByUser(user);
        Resume latestResume = resumes.isEmpty() ? null : resumes.get(resumes.size() - 1);

        Application application = new Application();
        application.setUser(user);
        application.setJob(job);
        application.setResume(latestResume);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(LocalDateTime.now());

        return applicationRepository.save(application);
    }

    public List<Application> getApplicationsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        return applicationRepository.findByUser(user);
    }

    public List<Application> getApplicationsByJob(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));
        return applicationRepository.findByJob(job);
    }

    public Application getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + id));
    }

    public Application updateStatus(Long applicationId, ApplicationStatus status) {

        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + applicationId));
        app.setStatus(status);

        // 🔥 SEND EMAIL IF SELECTED
        if (status == ApplicationStatus.SELECTED) {
            String email = app.getUser().getEmail();
            String jobTitle = app.getJob().getTitle();
            try {
                emailService.sendSelectionEmail(email, jobTitle);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 📧 SEND EMAIL IF REJECTED
        if (status == ApplicationStatus.REJECTED) {
            String email = app.getUser().getEmail();
            String jobTitle = app.getJob().getTitle();
            try {
                emailService.sendRejectionEmail(email, jobTitle);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return applicationRepository.save(app);

    }

    @Autowired
    private EmailService emailService;

    public List<Application> getApplicationsByRecruiter(Long recruiterId) {
        return applicationRepository.findByJobRecruiterId(recruiterId);
    }
}
