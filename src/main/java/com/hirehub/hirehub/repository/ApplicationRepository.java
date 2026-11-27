package com.hirehub.hirehub.repository;

import com.hirehub.hirehub.entity.Application;
import com.hirehub.hirehub.entity.ApplicationStatus;
import com.hirehub.hirehub.entity.Job;
import com.hirehub.hirehub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByUser(User user);

    List<Application> findByJob(Job job);

    Optional<Application> findByUserAndJob(User user, Job job);

    List<Application> findByStatus(ApplicationStatus status);

    long countByStatus(ApplicationStatus status);

    List<Application> findByJobRecruiterId(Long recruiterId);
}
