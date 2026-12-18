package com.resumestudio.application.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "job_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "template_id")
    private UUID templateId;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "role_title", nullable = false)
    private String roleTitle;

    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_channel", nullable = false)
    private ApplicationChannel applicationChannel;

    @Column(name = "source_url")
    private String sourceUrl;

    @Column(name = "raw_jd_text", columnDefinition = "TEXT")
    private String rawJdText;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "extracted_skills", columnDefinition = "text[]", nullable = false)
    @Builder.Default
    private List<String> extractedSkills = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "matched_skills", columnDefinition = "text[]", nullable = false)
    @Builder.Default
    private List<String> matchedSkills = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "missing_skills", columnDefinition = "text[]", nullable = false)
    @Builder.Default
    private List<String> missingSkills = new ArrayList<>();

    @Column(name = "ats_match_score")
    private Integer atsMatchScore;

    @Column(name = "recruiter_name")
    private String recruiterName;

    @Column(name = "recruiter_email")
    private String recruiterEmail;

    @Column(name = "recruiter_phone")
    private String recruiterPhone;

    @Column(name = "gmail_thread_id")
    private String gmailThreadId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tailored_content_json", columnDefinition = "jsonb")
    private Map<String, Object> tailoredContentJson;

    @Column(name = "outreach_draft", columnDefinition = "TEXT")
    private String outreachDraft;

    @Column(name = "drive_file_id")
    private String driveFileId;

    @Column(name = "drive_file_url")
    private String driveFileUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.DRAFTED;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "interview_prep_guide", columnDefinition = "jsonb")
    private Map<String, Object> interviewPrepGuide;

    @Column(name = "applied_at")
    private Instant appliedAt;

    @Column(name = "follow_up_due_at")
    private Instant followUpDueAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
