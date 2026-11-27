package com.hirehub.hirehub.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    @JsonIgnore
    private String password;

    @Column(unique = true)
    private String phone;

    // ─── Profile fields ────────────────────────────────────────────────
    private String headline;          // e.g. "Full Stack Dev with 3 yrs exp"

    @Column(length = 1000)
    private String skills;            // comma-separated: "Java,React,MySQL"

    private String degree;
    private String college;
    private String experience;        // fresher / 1 / 2 / 3 / 5+
    private String expectedSalary;

    // Recruiter-specific fields
    private String companyName;       // e.g. "Infosys", "TCS"
    private String designation;       // HR Manager, Talent Lead ...
    private String industry;
    private String companySize;
    private String companyWebsite;
    // ───────────────────────────────────────────────────────────────────


    private LocalDateTime createdAt = LocalDateTime.now();

    private boolean isActive = true;

    // For RECRUITER users — which company they belong to
    // NULL for candidates (ROLE_USER)
    @ManyToOne
    @JoinColumn(name = "company_id", nullable = true)
    private Company company;

    // Relationship with roles
    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<Application> applications;
}
