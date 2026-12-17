package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.ProjectCreateRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll(Sort.by(Sort.Direction.ASC, "projectId")).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (!StringUtils.hasText(skill)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'skill' is required");
        }
        return projectRepository.findBySkill(skill.trim()).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }
        return projectRepository.findByDeveloperId(id).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(ProjectCreateRequestDTO request) {
        requireText(request.getProjectTitle(), "projectTitle");
        requireText(request.getDescription(), "description");
        Developer owner = resolveOwner(request.getOwnerId());
        requireUniqueTitle(owner.getDeveloperId(), request.getProjectTitle().trim(), null);

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setDescription(request.getDescription().trim());
        project.setOwner(owner);
        project.setGithubUrl(trimToNull(request.getGithubUrl()));
        project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        project.setMembers(resolveMembers(project, request.getMemberIds()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, ProjectCreateRequestDTO request) {
        Project project = findProject(id);
        requireText(request.getProjectTitle(), "projectTitle");
        requireText(request.getDescription(), "description");
        Developer owner = resolveOwner(request.getOwnerId());
        requireUniqueTitle(owner.getDeveloperId(), request.getProjectTitle().trim(), id);

        project.setProjectTitle(request.getProjectTitle().trim());
        project.setDescription(request.getDescription().trim());
        project.setOwner(owner);
        project.setGithubUrl(trimToNull(request.getGithubUrl()));
        project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        replaceMembers(project, resolveMembers(project, request.getMemberIds()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, ProjectPatchRequestDTO request) {
        Project project = findProject(id);

        if (request.isProjectTitleSet()) {
            requireText(request.getProjectTitle(), "projectTitle");
        }
        if (request.isDescriptionSet()) {
            requireText(request.getDescription(), "description");
            project.setDescription(request.getDescription().trim());
        }

        Developer owner = request.isOwnerIdSet() ? resolveOwner(request.getOwnerId()) : project.getOwner();
        String title = request.isProjectTitleSet() ? request.getProjectTitle().trim() : project.getProjectTitle();
        requireUniqueTitle(owner.getDeveloperId(), title, id);

        project.setProjectTitle(title);
        project.setOwner(owner);

        if (request.isGithubUrlSet()) {
            project.setGithubUrl(trimToNull(request.getGithubUrl()));
        }
        if (request.isTechStackSet()) {
            project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        }
        if (request.isMemberIdsSet()) {
            replaceMembers(project, resolveMembers(project, request.getMemberIds()));
        }

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        Project project = findProject(id);
        projectRepository.delete(project);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer resolveOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field 'ownerId' is required");
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown ownerId: " + ownerId));
    }

    private List<ProjectMember> resolveMembers(Project project, List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long memberId : memberIds) {
            if (memberId == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Member id must not be null");
            }
            uniqueIds.add(memberId);
        }

        Map<Long, Developer> developersById = developerRepository.findAllById(uniqueIds).stream()
                .collect(Collectors.toMap(Developer::getDeveloperId, Function.identity()));

        List<Long> missing = uniqueIds.stream().filter(id -> !developersById.containsKey(id)).sorted().toList();
        if (!missing.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown developer id(s) in memberIds: " + missing);
        }

        List<ProjectMember> members = new ArrayList<>();
        for (Long memberId : uniqueIds) {
            members.add(new ProjectMember(developersById.get(memberId), project, ProjectMemberRole.CONTRIBUTOR));
        }
        return members;
    }

    private void replaceMembers(Project project, List<ProjectMember> newMembers) {
        project.getMembers().clear();
        projectRepository.flush();
        project.addMembers(newMembers);
    }

    private void requireUniqueTitle(Long ownerId, String projectTitle, Long currentProjectId) {
        boolean duplicate = currentProjectId == null
                ? projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(ownerId, projectTitle)
                : projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                        ownerId, projectTitle, currentProjectId);
        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project '" + projectTitle + "' already exists for developer id " + ownerId);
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
