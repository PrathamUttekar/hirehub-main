package com.hirehub.hirehub.service;

import com.hirehub.hirehub.dto.AdminReportDTO;
import com.hirehub.hirehub.entity.ApplicationStatus;
import com.hirehub.hirehub.repository.ApplicationRepository;
import com.hirehub.hirehub.repository.JobRepository;
import com.hirehub.hirehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public AdminReportDTO getAdminReport() {

        long totalUsers = userRepository.count();
        long totalJobs = jobRepository.count();
        long totalApplications = applicationRepository.count();
        long selected = applicationRepository.countByStatus(ApplicationStatus.SELECTED);
        long rejected = applicationRepository.countByStatus(ApplicationStatus.REJECTED);

        return new AdminReportDTO(
                totalUsers,
                totalJobs,
                totalApplications,
                selected,
                rejected
        );
    }
}