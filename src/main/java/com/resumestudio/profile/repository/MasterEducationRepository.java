package com.resumestudio.profile.repository;

import com.resumestudio.profile.entity.MasterEducation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MasterEducationRepository extends JpaRepository<MasterEducation, UUID> {
    List<MasterEducation> findByProfileIdOrderByDisplayOrderAsc(UUID profileId);
    Optional<MasterEducation> findByIdAndProfileId(UUID id, UUID profileId);
}
