
package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                 SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id));

        return toResponse(developer);
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        checkDuplicateDetails(request.getEmail(), request.getPhoneNumber(), null);

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setSkills(getSkills(request.getSkillIds()));
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        return toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id,
                                               UpdateDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id));

        checkDuplicateDetails(request.getEmail(), request.getPhoneNumber(), id);

        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setSkills(getSkills(request.getSkillIds()));
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        return toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id,
                                              PatchDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id));

        if (request.getEmail() != null || request.getPhoneNumber() != null) {
            String email = request.getEmail() != null
                    ? request.getEmail() : developer.getEmail();

            String phoneNumber = request.getPhoneNumber() != null
                    ? request.getPhoneNumber() : developer.getPhoneNumber();

            checkDuplicateDetails(email, phoneNumber, id);
        }

        if (request.getName() != null) {
            developer.setName(request.getName());
        }

        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }

        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }

        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }

        if (request.getSkillIds() != null) {
            developer.setSkills(getSkills(request.getSkillIds()));
        }

        if (request.getLinkedInURL() != null) {
            developer.setLinkedInURL(request.getLinkedInURL());
        }

        if (request.getGithubInURL() != null) {
            developer.setGithubInURL(request.getGithubInURL());
        }

        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }

        return toResponse(developerRepository.save(developer));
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

    private void checkDuplicateDetails(String email, String phoneNumber, Long currentId) {
        developerRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new IllegalStateException("Email already exists");
            }
        });

        developerRepository.findByPhoneNumber(phoneNumber).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new IllegalStateException("Phone number already exists");
            }
        });
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();

        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());

        response.setSkills(developer.getSkills()
                .stream()
                .map(Skill::getName)
                .collect(Collectors.toList()));

        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        return response;
    }
}
