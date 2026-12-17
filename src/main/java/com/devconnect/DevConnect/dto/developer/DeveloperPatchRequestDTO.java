package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public class DeveloperPatchRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(min = 8, max = 16, message = "Phone number must be between 8 and 16 length")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    private List<String> skills;

    private boolean nameSet;
    private boolean emailSet;
    private boolean phoneNumberSet;
    private boolean bioSet;
    private boolean githubUrlSet;
    private boolean linkedInUrlSet;
    private boolean yearsOfExperienceSet;
    private boolean skillsSet;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameSet = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailSet = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberSet = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioSet = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlSet = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlSet = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceSet = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsSet = true;
    }

    @JsonIgnore
    public boolean isNameSet() {
        return nameSet;
    }

    @JsonIgnore
    public boolean isEmailSet() {
        return emailSet;
    }

    @JsonIgnore
    public boolean isPhoneNumberSet() {
        return phoneNumberSet;
    }

    @JsonIgnore
    public boolean isBioSet() {
        return bioSet;
    }

    @JsonIgnore
    public boolean isGithubUrlSet() {
        return githubUrlSet;
    }

    @JsonIgnore
    public boolean isLinkedInUrlSet() {
        return linkedInUrlSet;
    }

    @JsonIgnore
    public boolean isYearsOfExperienceSet() {
        return yearsOfExperienceSet;
    }

    @JsonIgnore
    public boolean isSkillsSet() {
        return skillsSet;
    }
}
