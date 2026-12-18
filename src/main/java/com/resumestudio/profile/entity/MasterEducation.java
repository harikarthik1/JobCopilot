package com.resumestudio.profile.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "master_educations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MasterEducation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(nullable = false)
    private String institution;

    @Column(nullable = false)
    private String degree;

    private String duration;

    private String score;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private int displayOrder = 0;
}
