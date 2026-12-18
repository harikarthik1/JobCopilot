package com.resumestudio.profile.repository;

import com.resumestudio.profile.entity.MasterProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MasterProjectRepository extends JpaRepository<MasterProject, UUID> {
    List<MasterProject> findByProfileIdOrderByDisplayOrderAsc(UUID profileId);
    Optional<MasterProject> findByIdAndProfileId(UUID id, UUID profileId);
}
