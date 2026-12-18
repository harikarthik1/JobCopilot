package com.resumestudio.profile.service;

import com.resumestudio.common.exception.ResourceNotFoundException;
import com.resumestudio.profile.dto.ProfileDtos;
import com.resumestudio.profile.entity.*;
import com.resumestudio.profile.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class MasterProfileService {

    private final MasterProfileRepository profileRepository;
    private final MasterExperienceRepository experienceRepository;
    private final MasterProjectRepository projectRepository;
    private final MasterSkillRepository skillRepository;
    private final MasterEducationRepository educationRepository;

    public MasterProfileService(
            MasterProfileRepository profileRepository,
            MasterExperienceRepository experienceRepository,
            MasterProjectRepository projectRepository,
            MasterSkillRepository skillRepository,
            MasterEducationRepository educationRepository
    ) {
        this.profileRepository = profileRepository;
        this.experienceRepository = experienceRepository;
        this.projectRepository = projectRepository;
        this.skillRepository = skillRepository;
        this.educationRepository = educationRepository;
    }

    @Transactional
    public ProfileDtos.MasterProfileResponse getFullProfile(UUID userId) {
        MasterProfile profile = getOrCreateProfile(userId);
        UUID profileId = profile.getId();

        List<ProfileDtos.ExperienceResponse> experiences = experienceRepository
                .findByProfileIdOrderByDisplayOrderAsc(profileId).stream()
                .map(this::toExperienceResponse)
                .toList();
        List<ProfileDtos.ProjectResponse> projects = projectRepository
                .findByProfileIdOrderByDisplayOrderAsc(profileId).stream()
                .map(this::toProjectResponse)
                .toList();
        List<ProfileDtos.SkillResponse> skills = skillRepository
                .findByProfileIdOrderByDisplayOrderAsc(profileId).stream()
                .map(this::toSkillResponse)
                .toList();
        List<ProfileDtos.EducationResponse> educations = educationRepository
                .findByProfileIdOrderByDisplayOrderAsc(profileId).stream()
                .map(this::toEducationResponse)
                .toList();

        return new ProfileDtos.MasterProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getHeadline(),
                profile.getSummary(),
                profile.getEmbeddingStatus(),
                profile.getUpdatedAt(),
                experiences,
                projects,
                skills,
                educations
        );
    }

    @Transactional
    public ProfileDtos.MasterProfileResponse updateProfile(UUID userId, ProfileDtos.UpdateProfileRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        profile.setHeadline(request.headline());
        profile.setSummary(request.summary());
        profile.setEmbeddingStatus(EmbeddingStatus.PENDING_SYNC);
        profileRepository.save(profile);
        return getFullProfile(userId);
    }

    @Transactional
    public ProfileDtos.ExperienceResponse addExperience(UUID userId, ProfileDtos.ExperienceRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterExperience entity = MasterExperience.builder()
                .profileId(profile.getId())
                .companyName(request.companyName())
                .roleTitle(request.roleTitle())
                .location(request.location())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .bullets(copyOrEmpty(request.bullets()))
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .embeddingStatus(EmbeddingStatus.PENDING_SYNC)
                .build();
        return toExperienceResponse(experienceRepository.save(entity));
    }

    @Transactional
    public ProfileDtos.ExperienceResponse updateExperience(UUID userId, UUID experienceId, ProfileDtos.ExperienceRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterExperience entity = experienceRepository.findByIdAndProfileId(experienceId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Experience not found"));

        entity.setCompanyName(request.companyName());
        entity.setRoleTitle(request.roleTitle());
        entity.setLocation(request.location());
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
        entity.setBullets(copyOrEmpty(request.bullets()));
        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        entity.setEmbeddingStatus(EmbeddingStatus.PENDING_SYNC);
        return toExperienceResponse(experienceRepository.save(entity));
    }

    @Transactional
    public void deleteExperience(UUID userId, UUID experienceId) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterExperience entity = experienceRepository.findByIdAndProfileId(experienceId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Experience not found"));
        experienceRepository.delete(entity);
    }

    @Transactional
    public ProfileDtos.ProjectResponse addProject(UUID userId, ProfileDtos.ProjectRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterProject entity = MasterProject.builder()
                .profileId(profile.getId())
                .title(request.title())
                .techStack(copyOrEmpty(request.techStack()))
                .liveUrl(request.liveUrl())
                .repoUrl(request.repoUrl())
                .bullets(copyOrEmpty(request.bullets()))
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .embeddingStatus(EmbeddingStatus.PENDING_SYNC)
                .build();
        return toProjectResponse(projectRepository.save(entity));
    }

    @Transactional
    public ProfileDtos.ProjectResponse updateProject(UUID userId, UUID projectId, ProfileDtos.ProjectRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterProject entity = projectRepository.findByIdAndProfileId(projectId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        entity.setTitle(request.title());
        entity.setTechStack(copyOrEmpty(request.techStack()));
        entity.setLiveUrl(request.liveUrl());
        entity.setRepoUrl(request.repoUrl());
        entity.setBullets(copyOrEmpty(request.bullets()));
        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        entity.setEmbeddingStatus(EmbeddingStatus.PENDING_SYNC);
        return toProjectResponse(projectRepository.save(entity));
    }

    @Transactional
    public void deleteProject(UUID userId, UUID projectId) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterProject entity = projectRepository.findByIdAndProfileId(projectId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        projectRepository.delete(entity);
    }

    @Transactional
    public ProfileDtos.SkillResponse addSkill(UUID userId, ProfileDtos.SkillRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterSkill entity = MasterSkill.builder()
                .profileId(profile.getId())
                .category(request.category())
                .skills(copyOrEmpty(request.skills()))
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();
        markProfilePendingSync(profile);
        return toSkillResponse(skillRepository.save(entity));
    }

    @Transactional
    public ProfileDtos.SkillResponse updateSkill(UUID userId, UUID skillId, ProfileDtos.SkillRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterSkill entity = skillRepository.findByIdAndProfileId(skillId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill group not found"));

        entity.setCategory(request.category());
        entity.setSkills(copyOrEmpty(request.skills()));
        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        markProfilePendingSync(profile);
        return toSkillResponse(skillRepository.save(entity));
    }

    @Transactional
    public void deleteSkill(UUID userId, UUID skillId) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterSkill entity = skillRepository.findByIdAndProfileId(skillId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill group not found"));
        skillRepository.delete(entity);
        markProfilePendingSync(profile);
    }

    @Transactional
    public ProfileDtos.EducationResponse addEducation(UUID userId, ProfileDtos.EducationRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterEducation entity = MasterEducation.builder()
                .profileId(profile.getId())
                .institution(request.institution())
                .degree(request.degree())
                .duration(request.duration())
                .score(request.score())
                .displayOrder(request.displayOrder() != null ? request.displayOrder() : 0)
                .build();
        markProfilePendingSync(profile);
        return toEducationResponse(educationRepository.save(entity));
    }

    @Transactional
    public ProfileDtos.EducationResponse updateEducation(UUID userId, UUID educationId, ProfileDtos.EducationRequest request) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterEducation entity = educationRepository.findByIdAndProfileId(educationId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education entry not found"));

        entity.setInstitution(request.institution());
        entity.setDegree(request.degree());
        entity.setDuration(request.duration());
        entity.setScore(request.score());
        if (request.displayOrder() != null) {
            entity.setDisplayOrder(request.displayOrder());
        }
        markProfilePendingSync(profile);
        return toEducationResponse(educationRepository.save(entity));
    }

    @Transactional
    public void deleteEducation(UUID userId, UUID educationId) {
        MasterProfile profile = getOrCreateProfile(userId);
        MasterEducation entity = educationRepository.findByIdAndProfileId(educationId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education entry not found"));
        educationRepository.delete(entity);
        markProfilePendingSync(profile);
    }

    private MasterProfile getOrCreateProfile(UUID userId) {
        return profileRepository.findByUserId(userId)
                .orElseGet(() -> profileRepository.save(MasterProfile.builder()
                        .userId(userId)
                        .embeddingStatus(EmbeddingStatus.PENDING_SYNC)
                        .build()));
    }

    private void markProfilePendingSync(MasterProfile profile) {
        profile.setEmbeddingStatus(EmbeddingStatus.PENDING_SYNC);
        profileRepository.save(profile);
    }

    private List<String> copyOrEmpty(List<String> items) {
        return items != null ? List.copyOf(items) : Collections.emptyList();
    }

    private ProfileDtos.ExperienceResponse toExperienceResponse(MasterExperience e) {
        return new ProfileDtos.ExperienceResponse(
                e.getId(), e.getCompanyName(), e.getRoleTitle(), e.getLocation(),
                e.getStartDate(), e.getEndDate(), e.getBullets(), e.getDisplayOrder(),
                e.getEmbeddingStatus(), e.getUpdatedAt()
        );
    }

    private ProfileDtos.ProjectResponse toProjectResponse(MasterProject p) {
        return new ProfileDtos.ProjectResponse(
                p.getId(), p.getTitle(), p.getTechStack(), p.getLiveUrl(), p.getRepoUrl(),
                p.getBullets(), p.getDisplayOrder(), p.getEmbeddingStatus(), p.getUpdatedAt()
        );
    }

    private ProfileDtos.SkillResponse toSkillResponse(MasterSkill s) {
        return new ProfileDtos.SkillResponse(s.getId(), s.getCategory(), s.getSkills(), s.getDisplayOrder());
    }

    private ProfileDtos.EducationResponse toEducationResponse(MasterEducation e) {
        return new ProfileDtos.EducationResponse(
                e.getId(), e.getInstitution(), e.getDegree(), e.getDuration(), e.getScore(), e.getDisplayOrder()
        );
    }
}
