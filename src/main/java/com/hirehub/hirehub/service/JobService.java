package com.hirehub.hirehub.service;

import com.hirehub.hirehub.dto.JobRequest;
import com.hirehub.hirehub.entity.Job;
import com.hirehub.hirehub.entity.JobCategory;
import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.repository.JobCategoryRepository;
import com.hirehub.hirehub.repository.JobRepository;
import com.hirehub.hirehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobCategoryRepository jobCategoryRepository;

    // ✅ POST JOB — resolves IDs to managed entities before saving
    public Job postJob(JobRequest req) {
        // Resolve required recruiter
        User recruiter = userRepository.findById(req.getRecruiterId())
                .orElseThrow(() -> new RuntimeException("Recruiter not found with id: " + req.getRecruiterId()));

        // Resolve optional category
        JobCategory category = null;
        if (req.getCategoryId() != null) {
            category = jobCategoryRepository.findById(req.getCategoryId().intValue())
                    .orElse(null); // silently ignore unknown category IDs
        }

        Job job = new Job();
        job.setTitle(req.getTitle());
        job.setDescription(req.getDescription());
        job.setLocation(req.getLocation());
        job.setSalary(req.getSalary());
        job.setRecruiter(recruiter);
        job.setCategory(category);
        // company is optional; left null until recruiter links company in profile

        return jobRepository.save(job);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    // ⚡ Spring Data Pagination: Efficient database querying with sorting
    public org.springframework.data.domain.Page<Job> getJobsPaginated(int page, int size) {
        org.springframework.data.domain.Pageable pageable = 
                org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by("createdAt").descending());
        return jobRepository.findAll(pageable);
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
    }

    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new RuntimeException("Job not found with id: " + id);
        }
        jobRepository.deleteById(id);
    }

    public List<Job> searchJobs(String keyword) {
        return jobRepository.findByTitleContaining(keyword);
    }

    public List<Job> getJobsByRecruiter(User recruiter) {
        return jobRepository.findByRecruiter(recruiter);
    }

    public List<Job> getJobsByRecruiterId(Long recruiterId) {
        return jobRepository.findByRecruiterId(recruiterId);
    }
}
