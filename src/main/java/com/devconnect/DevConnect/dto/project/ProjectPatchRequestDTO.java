package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public class ProjectPatchRequestDTO {

    @Size(min = 2, max = 200, message = "Project title must be between 2 and 200 characters")
    private String projectTitle;

    @Size(max = 4000, message = "Description must not exceed 4000 characters")
    private String description;

    private List<String> techStack;

    @Positive(message = "Owner id must be positive")
    private Long ownerId;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<Long> memberIds;

    private boolean projectTitleSet;
    private boolean descriptionSet;
    private boolean techStackSet;
    private boolean ownerIdSet;
    private boolean githubUrlSet;
    private boolean memberIdsSet;

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleSet = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionSet = true;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackSet = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdSet = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlSet = true;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
        this.memberIdsSet = true;
    }

    @JsonIgnore
    public boolean isProjectTitleSet() {
        return projectTitleSet;
    }

    @JsonIgnore
    public boolean isDescriptionSet() {
        return descriptionSet;
    }

    @JsonIgnore
    public boolean isTechStackSet() {
        return techStackSet;
    }

    @JsonIgnore
    public boolean isOwnerIdSet() {
        return ownerIdSet;
    }

    @JsonIgnore
    public boolean isGithubUrlSet() {
        return githubUrlSet;
    }

    @JsonIgnore
    public boolean isMemberIdsSet() {
        return memberIdsSet;
    }
}
