package com.resumestudio.application.repository;

import com.resumestudio.application.entity.ApplicationChannel;
import com.resumestudio.application.entity.ApplicationStatus;
import com.resumestudio.application.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobApplicationRepository extends JpaRepository<JobApplication, UUID> {

    Optional<JobApplication> findByIdAndUserId(UUID id, UUID userId);

    @Query("""
            SELECT a FROM JobApplication a
            WHERE a.userId = :userId
              AND (:status IS NULL OR a.status = :status)
              AND (:channel IS NULL OR a.applicationChannel = :channel)
            ORDER BY a.updatedAt DESC
            """)
    Page<JobApplication> findFiltered(
            @Param("userId") UUID userId,
            @Param("status") ApplicationStatus status,
            @Param("channel") ApplicationChannel channel,
            Pageable pageable
    );

    @Query("""
            SELECT a FROM JobApplication a
            WHERE a.userId = :userId
              AND (
                  LOWER(a.companyName) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(COALESCE(a.recruiterEmail, '')) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR COALESCE(a.recruiterPhone, '') LIKE CONCAT('%', :q, '%')
              )
            ORDER BY a.updatedAt DESC
            """)
    List<JobApplication> lookupRecruiterCallCard(
            @Param("userId") UUID userId,
            @Param("q") String query
    );
}
