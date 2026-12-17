package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;

import java.util.List;

public interface DeveloperService {

    /*

     */
    public List<DeveloperResponseDTO> getAllDevelopers();

    public DeveloperResponseDTO getDeveloperById(Long developerId);

    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill, String name);

    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO);

    DeveloperResponseDTO updateDeveloper(Long developerId, CreateDeveloperRequestDTO request);

    DeveloperResponseDTO patchDeveloper(Long developerId, DeveloperPatchRequestDTO request);
}
