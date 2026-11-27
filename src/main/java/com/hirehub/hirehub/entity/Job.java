package com.hirehub.hirehub.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    private String location;

    private Double salary;

    private LocalDateTime createdAt = LocalDateTime.now();

    // Company relation — nullable so recruiters can post jobs before company is linked
    @ManyToOne
    @JoinColumn(name = "company_id", nullable = true)
    private Company company;

    // Recruiter (User) who posted the job
    @ManyToOne
    @JoinColumn(name = "recruiter_id")
    private User recruiter;

    // Job Category — now wired in so job_category table is used
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = true)
    private JobCategory category;

    // Applications
    @JsonIgnore
    @OneToMany(mappedBy = "job")
    private List<Application> applications;
}

