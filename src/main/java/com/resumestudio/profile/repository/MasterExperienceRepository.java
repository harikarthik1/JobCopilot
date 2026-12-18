package com.resumestudio.profile.repository;

import com.resumestudio.profile.entity.MasterExperience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MasterExperienceRepository extends JpaRepository<MasterExperience, UUID> {
    List<MasterExperience> findByProfileIdOrderByDisplayOrderAsc(UUID profileId);
    Optional<MasterExperience> findByIdAndProfileId(UUID id, UUID profileId);
}
