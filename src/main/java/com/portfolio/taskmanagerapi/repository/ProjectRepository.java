package com.portfolio.taskmanagerapi.repository;

import com.portfolio.taskmanagerapi.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    @Query("SELECT p FROM Project p WHERE p.owner.id = :userId OR EXISTS " +
            "(SELECT pm FROM ProjectMember pm WHERE pm.project = p AND pm.user.id = :userId)")
    Page<Project> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT p FROM Project p LEFT JOIN FETCH p.members WHERE p.id = :id")
    Optional<Project> findByIdWithMembers(@Param("id") UUID id);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Project p " +
            "WHERE p.id = :projectId AND (p.owner.id = :userId OR EXISTS " +
            "(SELECT pm FROM ProjectMember pm WHERE pm.project.id = :projectId AND pm.user.id = :userId))")
    boolean isUserMemberOfProject(@Param("projectId") UUID projectId, @Param("userId") UUID userId);
}
