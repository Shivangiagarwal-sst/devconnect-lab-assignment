package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByProjectTitle(String projectTitle);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Project> findProjectsBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members pm " +
            "WHERE p.projectOwner.id = :developerId " +
            "OR pm.developer.id = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}