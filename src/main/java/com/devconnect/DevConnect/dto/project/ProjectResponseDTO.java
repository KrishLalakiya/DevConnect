package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private List<String> techStack;
    private Long ownerId;
    private String ownerName;
    private String githubUrl;
    private List<MemberSummary> members;
    private LocalDateTime createdAt;

    public static class MemberSummary {
        private Long developerId;
        private String developerName;
        private ProjectMemberRole role;
        private LocalDateTime joinedAt;

        public MemberSummary() {
        }

        public static MemberSummary from(ProjectMember member) {
            MemberSummary summary = new MemberSummary();
            summary.developerId = member.getDeveloper().getDeveloperId();
            summary.developerName = member.getDeveloper().getName();
            summary.role = member.getRole();
            summary.joinedAt = member.getJoinedAt();
            return summary;
        }

        public Long getDeveloperId() {
            return developerId;
        }

        public String getDeveloperName() {
            return developerName;
        }

        public ProjectMemberRole getRole() {
            return role;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }
    }

    public ProjectResponseDTO() {
    }

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.projectId = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.techStack = project.getTechStack() != null
                ? project.getTechStack().stream().map(skill -> skill.getName()).sorted().collect(Collectors.toList())
                : List.of();
        if (project.getOwner() != null) {
            response.ownerId = project.getOwner().getDeveloperId();
            response.ownerName = project.getOwner().getName();
        }
        response.githubUrl = project.getGithubUrl();
        response.members = project.getMembers() != null
                ? project.getMembers().stream().map(MemberSummary::from).collect(Collectors.toList())
                : List.of();
        response.createdAt = project.getCreatedAt();
        return response;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public List<MemberSummary> getMembers() {
        return members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
