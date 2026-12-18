package com.resumestudio.template.dto;

import java.util.List;

public record TailoredResumeContentDto(
        String fullName,
        String email,
        String phone,
        String location,
        String linkedinUrl,
        String githubUrl,
        String headline,
        String summary,
        List<ExperienceItem> experiences,
        List<ProjectItem> projects,
        List<SkillItem> skills,
        List<EducationItem> educations
) {
    public record ExperienceItem(
            String companyName,
            String roleTitle,
            String location,
            String startDate,
            String endDate,
            List<String> bullets
    ) {
    }

    public record ProjectItem(
            String title,
            List<String> techStack,
            String liveUrl,
            String repoUrl,
            List<String> bullets
    ) {
    }

    public record SkillItem(
            String category,
            List<String> skills
    ) {
    }

    public record EducationItem(
            String institution,
            String degree,
            String duration,
            String score
    ) {
    }

    public static TailoredResumeContentDto sample() {
        return new TailoredResumeContentDto(
                "Alex Rivera",
                "alex.rivera@example.com",
                "+1-555-0199",
                "San Francisco, CA",
                "https://linkedin.com/in/alexrivera",
                "https://github.com/alexrivera",
                "Senior Backend Engineer",
                "Distributed systems engineer specializing in Java, Spring Boot, and PostgreSQL.",
                List.of(new ExperienceItem(
                        "Acme Cloud",
                        "Senior Software Engineer",
                        "Remote",
                        "Jan 2022",
                        "Present",
                        List.of("Reduced API p99 latency by 42% through query optimization.")
                )),
                List.of(new ProjectItem(
                        "Resume Studio",
                        List.of("Java 27", "Spring Boot", "PostgreSQL"),
                        "https://resumestudio.example.com",
                        "https://github.com/alexrivera/resume-studio",
                        List.of("Built deterministic ATS PDF export pipeline.")
                )),
                List.of(new SkillItem("Backend", List.of("Java", "Spring Boot", "PostgreSQL"))),
                List.of(new EducationItem("State University", "B.S. Computer Science", "2016 - 2020", "3.9 GPA"))
        );
    }
}
