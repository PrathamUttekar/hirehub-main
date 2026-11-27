package com.hirehub.hirehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for POST /api/jobs — frontend sends raw IDs instead of full entities.
 * JobService resolves recruiterId → User and categoryId → JobCategory before saving.
 */
@Getter
@Setter
@NoArgsConstructor
public class JobRequest {

    @NotBlank(message = "Job title is required")
    @Size(min = 3, max = 150, message = "Job title must be between 3 and 150 characters")
    private String title;

    @NotBlank(message = "Job description is required")
    @Size(min = 10, max = 5000, message = "Job description must be at least 10 characters")
    private String description;

    @NotBlank(message = "Job location is required")
    private String location;

    @PositiveOrZero(message = "Salary must be a positive number")
    private Double salary;

    @NotNull(message = "Recruiter ID is required")
    private Long recruiterId;

    private Long categoryId; // Optional category ID
}
