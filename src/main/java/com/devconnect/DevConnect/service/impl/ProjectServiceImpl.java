
package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId));

        return toResponse(project);
    }

    @Override
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        Project project = new Project();

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(getDeveloper(request.getProjectOwnerId()));
        project.setTechStack(getSkills(request.getTechStackIds()));

        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId,
                                          UpdateProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId));

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(getDeveloper(request.getProjectOwnerId()));
        project.setTechStack(getSkills(request.getTechStackIds()));

        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse updateProject(Long projectId,
                                         PatchProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId));

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }

        if (request.getProjectDescription() != null) {
            project.setProjectDescription(request.getProjectDescription());
        }

        if (request.getSkills() != null) {
            project.setSkills(request.getSkills());
        }

        if (request.getProjectOwnerId() != null) {
            project.setProjectOwner(getDeveloper(request.getProjectOwnerId()));
        }

        if (request.getTechStackIds() != null) {
            project.setTechStack(getSkills(request.getTechStackIds()));
        }

        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }

        return toResponse(projectRepository.save(project));
    }

    private Developer getDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId));
    }

    private List<Skill> getSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }

        List<Skill> skills = skillRepository.findAllById(skillIds);

        if (skills.size() != skillIds.stream().distinct().count()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "One or more skills were not found");
        }

        return skills;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();

        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(project.getSkills());

        response.setProjectOwnerId(project.getProjectOwner().getId());

        response.setTechStack(project.getTechStack()
                .stream()
                .map(Skill::getName)
                .collect(Collectors.toList()));

        response.setMemberIds(project.getMembers()
                .stream()
                .map(ProjectMember::getDeveloper)
                .map(Developer::getId)
                .collect(Collectors.toList()));

        response.setProjectCreatedAt(project.getProjectCreatedAt());
        response.setGitHubUrl(project.getGitHubUrl());

        return response;
    }
}
