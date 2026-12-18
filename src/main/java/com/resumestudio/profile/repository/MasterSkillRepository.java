package com.resumestudio.profile.repository;

import com.resumestudio.profile.entity.MasterSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MasterSkillRepository extends JpaRepository<MasterSkill, UUID> {
    List<MasterSkill> findByProfileIdOrderByDisplayOrderAsc(UUID profileId);
    Optional<MasterSkill> findByIdAndProfileId(UUID id, UUID profileId);
}
