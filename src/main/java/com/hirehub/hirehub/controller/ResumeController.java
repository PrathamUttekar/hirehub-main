package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.entity.Resume;
import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.repository.ResumeRepository;
import com.hirehub.hirehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private UserRepository userRepository;

    // Directory where resumes are stored — can be overridden in application.properties
    @Value("${app.resume.upload-dir:uploads/resumes}")
    private String uploadDir;

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/resume/upload — multipart form: file + userId (IDOR protected)
    // ──────────────────────────────────────────────────────────────────────
    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file")   MultipartFile file,
            @RequestParam(value = "userId", required = false) Long userId,
            org.springframework.security.core.Authentication auth) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "No file selected"));
        }

        // Only allow PDF/DOC/DOCX (case-insensitive — e.g. report.PDF on Windows)
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.matches("(?i).*\\.(pdf|doc|docx)$")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Only PDF, DOC, and DOCX files are allowed"));
        }

        // 🛡️ IDOR Defense: prioritize authenticated user identity
        Long targetUserId = userId;
        if (auth != null) {
            User currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
            if (currentUser != null) {
                targetUserId = currentUser.getId();
            }
        }

        if (targetUserId == null) {
            return ResponseEntity.status(401).body(Map.of("message", "User must be authenticated to upload a resume."));
        }

        final Long finalUserId = targetUserId;
        return userRepository.findById(finalUserId).map(user -> {
            try {
                // Create upload directory if it doesn't exist
                Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
                Files.createDirectories(uploadPath);

                // 🛡️ Path Traversal Defense: sanitize original filename
                String cleanName = Paths.get(originalName).getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
                String safeFileName = finalUserId + "_" + System.currentTimeMillis() + "_" + cleanName;
                Path targetPath = uploadPath.resolve(safeFileName).normalize();

                // Verify file does not escape upload directory
                if (!targetPath.startsWith(uploadPath)) {
                    return ResponseEntity.badRequest().body(Map.of("message", "Invalid file name."));
                }

                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                // Save new Resume record (do NOT delete historical resumes to preserve foreign keys on past applications)
                Resume resume = new Resume();
                resume.setFilePath(targetPath.toString());
                resume.setUser(user);
                resumeRepository.save(resume);

                return ResponseEntity.ok(Map.of(
                        "message",  "Resume uploaded successfully",
                        "fileName", safeFileName,
                        "userId",   finalUserId
                ));

            } catch (IOException e) {
                return ResponseEntity.internalServerError()
                        .body(Map.of("message", "Failed to save file: " + e.getMessage()));
            }
        }).orElse(ResponseEntity.status(404).body(Map.of("message", "User not found")));
    }

    // ──────────────────────────────────────────────────────────────────────
    // GET /api/resume/user/{userId} — resume metadata
    // ──────────────────────────────────────────────────────────────────────
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getResumeByUser(@PathVariable Long userId) {
        return userRepository.findById(userId).map(user -> {
            List<Resume> resumes = resumeRepository.findByUser(user);
            if (resumes.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "No resume uploaded by this user"));
            }
            Resume latest = resumes.get(resumes.size() - 1);
            return ResponseEntity.ok(Map.of(
                    "id",          latest.getId(),
                    "filePath",    latest.getFilePath(),
                    "fileName",    extractFileName(latest.getFilePath()),
                    "uploadedAt",  latest.getUploadedAt().toString(),
                    "downloadUrl", "/api/resume/download/" + userId
            ));
        }).orElse(ResponseEntity.status(404).body(Map.of("message", "User not found")));
    }

    // ──────────────────────────────────────────────────────────────────────
    // GET /api/resume/download/{userId} — stream file (PDF inline / others download)
    // ──────────────────────────────────────────────────────────────────────
    @GetMapping("/download/{userId}")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long userId) {
        try {
            List<Resume> resumes = userRepository.findById(userId)
                    .map(resumeRepository::findByUser)
                    .orElse(List.of());

            if (resumes.isEmpty()) return ResponseEntity.notFound().build();

            Resume   latest   = resumes.get(resumes.size() - 1);
            Path     filePath = Paths.get(latest.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) return ResponseEntity.notFound().build();

            String fileName    = extractFileName(latest.getFilePath());
            String contentType = resolveContentType(fileName);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // GET /api/resume/file/{resumeId} — stream resume by specific resume ID
    // ──────────────────────────────────────────────────────────────────────
    @GetMapping("/file/{resumeId}")
    public ResponseEntity<Resource> downloadResumeById(@PathVariable Long resumeId) {
        try {
            Resume resume = resumeRepository.findById(resumeId).orElse(null);
            if (resume == null) return ResponseEntity.notFound().build();

            Path filePath = Paths.get(resume.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) return ResponseEntity.notFound().build();

            String fileName = extractFileName(resume.getFilePath());
            String contentType = resolveContentType(fileName);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    private String extractFileName(String path) {
        if (path == null) return "resume";
        return Paths.get(path).getFileName().toString();
    }

    private String resolveContentType(String fileName) {
        if (fileName.endsWith(".pdf"))  return "application/pdf";
        if (fileName.endsWith(".doc"))  return "application/msword";
        if (fileName.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        return "application/octet-stream";
    }
}

