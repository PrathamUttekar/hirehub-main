package com.hirehub.hirehub.repository;

import com.hirehub.hirehub.entity.JobCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JobCategoryRepository extends JpaRepository<JobCategory, Integer> {
    Optional<JobCategory> findByName(String name);
}
