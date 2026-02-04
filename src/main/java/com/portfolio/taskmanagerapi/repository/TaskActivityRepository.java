package com.portfolio.taskmanagerapi.repository;

import com.portfolio.taskmanagerapi.entity.TaskActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TaskActivityRepository extends JpaRepository<TaskActivity, UUID> {
    @Query("SELECT ta FROM TaskActivity ta JOIN FETCH ta.user WHERE ta.task.id = :taskId ORDER BY ta.createdAt DESC")
    Page<TaskActivity> findByTaskIdWithUser(@Param("taskId") UUID taskId, Pageable pageable);

    void deleteByTaskId(UUID taskId);
}
