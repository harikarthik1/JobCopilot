package com.resumestudio.profile.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "master_projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MasterProject {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(nullable = false)
    private String title;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "tech_stack", columnDefinition = "text[]", nullable = false)
    @Builder.Default
    private List<String> techStack = new ArrayList<>();

    @Column(name = "live_url")
    private String liveUrl;

    @Column(name = "repo_url")
    private String repoUrl;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "bullets", columnDefinition = "text[]", nullable = false)
    @Builder.Default
    private List<String> bullets = new ArrayList<>();

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private int displayOrder = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "embedding_status", nullable = false)
    @Builder.Default
    private EmbeddingStatus embeddingStatus = EmbeddingStatus.PENDING_SYNC;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "qdrant_point_ids", columnDefinition = "uuid[]", nullable = false)
    @Builder.Default
    private List<UUID> qdrantPointIds = new ArrayList<>();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    void onSave() {
        this.updatedAt = Instant.now();
    }
}
