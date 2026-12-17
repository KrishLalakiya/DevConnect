package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll(Sort.by(Sort.Direction.ASC, "developerId")).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill, String name) {
        if (!StringUtils.hasText(skill)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'skill' is required");
        }
        String trimmedSkill = skill.trim();
        List<Developer> developers = StringUtils.hasText(name)
                ? developerRepository.getDeveloperBySkillAndName(trimmedSkill, name.trim())
                : developerRepository.getDeveloperBySkill(trimmedSkill);
        return developers.stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        validateRequiredFields(request);
        requireUniqueContact(request.getEmail().trim(), request.getPhoneNumber().trim(), null);

        Developer developer = new Developer();
        applyFullUpdate(developer, request);
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, CreateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        validateRequiredFields(request);
        requireUniqueContact(request.getEmail().trim(), request.getPhoneNumber().trim(), developerId);

        applyFullUpdate(developer, request);
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long developerId, DeveloperPatchRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        if (request.isNameSet()) {
            requireText(request.getName(), "name");
            developer.setName(request.getName().trim());
        }
        if (request.isEmailSet()) {
            requireText(request.getEmail(), "email");
            String email = request.getEmail().trim();
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
            }
            developer.setEmail(email);
        }
        if (request.isPhoneNumberSet()) {
            requireText(request.getPhoneNumber(), "phoneNumber");
            String phone = request.getPhoneNumber().trim();
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
            }
            developer.setPhoneNumber(phone);
        }
        if (request.isBioSet()) {
            requireText(request.getBio(), "bio");
            developer.setBio(request.getBio().trim());
        }
        if (request.isYearsOfExperienceSet()) {
            if (request.getYearsOfExperience() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field 'yearsOfExperience' must not be null");
            }
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.isLinkedInUrlSet()) {
            developer.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        }
        if (request.isGithubUrlSet()) {
            developer.setGitHubURL(trimToNull(request.getGithubUrl()));
        }
        if (request.isSkillsSet()) {
            developer.setSkills(skillResolver.resolveSkills(request.getSkills()));
        }

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    private void applyFullUpdate(Developer developer, CreateDeveloperRequestDTO request) {
        developer.setName(request.getName().trim());
        developer.setEmail(request.getEmail().trim());
        developer.setPhoneNumber(request.getPhoneNumber().trim());
        developer.setBio(request.getBio().trim());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        developer.setGitHubURL(trimToNull(request.getGithubUrl()));
        developer.setSkills(skillResolver.resolveSkills(request.getSkills()));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void validateRequiredFields(CreateDeveloperRequestDTO request) {
        requireText(request.getName(), "name");
        requireText(request.getEmail(), "email");
        requireText(request.getPhoneNumber(), "phoneNumber");
        requireText(request.getBio(), "bio");
        if (request.getYearsOfExperience() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field 'yearsOfExperience' is required");
        }
    }

    private void requireUniqueContact(String email, String phoneNumber, Long currentDeveloperId) {
        boolean emailExists = currentDeveloperId == null
                ? developerRepository.existsByEmailIgnoreCase(email)
                : developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, currentDeveloperId);
        if (emailExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        boolean phoneExists = currentDeveloperId == null
                ? developerRepository.existsByPhoneNumber(phoneNumber)
                : developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, currentDeveloperId);
        if (phoneExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
        }
    }

    private static void requireText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field '" + field + "' is required");
        }
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
