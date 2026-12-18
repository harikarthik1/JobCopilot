package com.resumestudio.template.repository;

import com.resumestudio.template.entity.ResumeTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResumeTemplateRepository extends JpaRepository<ResumeTemplate, UUID> {
    List<ResumeTemplate> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<ResumeTemplate> findByIdAndUserId(UUID id, UUID userId);
    List<ResumeTemplate> findByUserIdAndIsDefaultTrue(UUID userId);
}
