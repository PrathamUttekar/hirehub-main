package com.hirehub.hirehub.repository;

import com.hirehub.hirehub.entity.Job;
import com.hirehub.hirehub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByLocation(String location);

    List<Job> findByRecruiter(User recruiter);

    List<Job> findByTitleContaining(String keyword);

    @Query("SELECT j FROM Job j WHERE j.recruiter.id = :recruiterId")
    List<Job> findByRecruiterId(@Param("recruiterId") Long recruiterId);

    long count();
}
