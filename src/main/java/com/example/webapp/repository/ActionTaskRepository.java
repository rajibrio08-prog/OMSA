package com.example.webapp.repository;

import com.example.webapp.model.ActionTask;
import com.example.webapp.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActionTaskRepository extends JpaRepository<ActionTask, Long> {

    List<ActionTask> findByStatus(TaskStatus status);

    List<ActionTask> findByTaskNameContainingIgnoreCase(String taskName);

    List<ActionTask> findByAssignToContainingIgnoreCase(String assignTo);
}
