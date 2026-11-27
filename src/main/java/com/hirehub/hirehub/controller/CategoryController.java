package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.entity.JobCategory;
import com.hirehub.hirehub.repository.JobCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private JobCategoryRepository jobCategoryRepository;

    @GetMapping
    public List<JobCategory> getAllCategories() {
        return jobCategoryRepository.findAll();
    }
}
