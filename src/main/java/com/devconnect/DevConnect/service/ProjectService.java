package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectCreateRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;

import java.util.List;

public interface ProjectService {

    public List<ProjectResponseDTO> getAllProjects();

    public ProjectResponseDTO getProjectById(Long id);

    public List<ProjectResponseDTO> getProjectsBySkill(String skill);

    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);

    public ProjectResponseDTO createProject(ProjectCreateRequestDTO request);

    public ProjectResponseDTO replaceProject(Long id, ProjectCreateRequestDTO request);

    public ProjectResponseDTO updateProject(Long id, ProjectPatchRequestDTO request);

    public void deleteProject(Long id);
}
