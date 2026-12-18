package com.resumestudio.profile.controller;

import com.resumestudio.auth.security.SecurityUtils;
import com.resumestudio.profile.dto.ProfileDtos;
import com.resumestudio.profile.service.MasterProfileService;
import com.resumestudio.profile.service.ResumeFileParser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
public class MasterProfileController {

    private final MasterProfileService profileService;
    private final ResumeFileParser resumeFileParser;

    public MasterProfileController(
            MasterProfileService profileService,
            ResumeFileParser resumeFileParser
    ) {
        this.profileService = profileService;
        this.resumeFileParser = resumeFileParser;
    }

    @GetMapping
    public ResponseEntity<ProfileDtos.MasterProfileResponse> getProfile() {
        return ResponseEntity.ok(profileService.getFullProfile(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping
    public ResponseEntity<ProfileDtos.MasterProfileResponse> updateProfile(
            @Valid @RequestBody ProfileDtos.UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(profileService.updateProfile(SecurityUtils.getCurrentUserId(), request));
    }

    @PostMapping("/experiences")
    public ResponseEntity<ProfileDtos.ExperienceResponse> addExperience(
            @Valid @RequestBody ProfileDtos.ExperienceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profileService.addExperience(SecurityUtils.getCurrentUserId(), request));
    }

    @PutMapping("/experiences/{id}")
    public ResponseEntity<ProfileDtos.ExperienceResponse> updateExperience(
            @PathVariable UUID id,
            @Valid @RequestBody ProfileDtos.ExperienceRequest request
    ) {
        return ResponseEntity.ok(profileService.updateExperience(SecurityUtils.getCurrentUserId(), id, request));
    }

    @DeleteMapping("/experiences/{id}")
    public ResponseEntity<Void> deleteExperience(@PathVariable UUID id) {
        profileService.deleteExperience(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/projects")
    public ResponseEntity<ProfileDtos.ProjectResponse> addProject(
            @Valid @RequestBody ProfileDtos.ProjectRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profileService.addProject(SecurityUtils.getCurrentUserId(), request));
    }

    @PutMapping("/projects/{id}")
    public ResponseEntity<ProfileDtos.ProjectResponse> updateProject(
            @PathVariable UUID id,
            @Valid @RequestBody ProfileDtos.ProjectRequest request
    ) {
        return ResponseEntity.ok(profileService.updateProject(SecurityUtils.getCurrentUserId(), id, request));
    }

    @DeleteMapping("/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable UUID id) {
        profileService.deleteProject(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/skills")
    public ResponseEntity<ProfileDtos.SkillResponse> addSkill(
            @Valid @RequestBody ProfileDtos.SkillRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profileService.addSkill(SecurityUtils.getCurrentUserId(), request));
    }

    @PutMapping("/skills/{id}")
    public ResponseEntity<ProfileDtos.SkillResponse> updateSkill(
            @PathVariable UUID id,
            @Valid @RequestBody ProfileDtos.SkillRequest request
    ) {
        return ResponseEntity.ok(profileService.updateSkill(SecurityUtils.getCurrentUserId(), id, request));
    }

    @DeleteMapping("/skills/{id}")
    public ResponseEntity<Void> deleteSkill(@PathVariable UUID id) {
        profileService.deleteSkill(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/educations")
    public ResponseEntity<ProfileDtos.EducationResponse> addEducation(
            @Valid @RequestBody ProfileDtos.EducationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profileService.addEducation(SecurityUtils.getCurrentUserId(), request));
    }

    @PutMapping("/educations/{id}")
    public ResponseEntity<ProfileDtos.EducationResponse> updateEducation(
            @PathVariable UUID id,
            @Valid @RequestBody ProfileDtos.EducationRequest request
    ) {
        return ResponseEntity.ok(profileService.updateEducation(SecurityUtils.getCurrentUserId(), id, request));
    }

    @DeleteMapping("/educations/{id}")
    public ResponseEntity<Void> deleteEducation(@PathVariable UUID id) {
        profileService.deleteEducation(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/parse-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileDtos.ParsedResumeTextResponse> parseFile(
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(resumeFileParser.extractText(file));
    }
}
