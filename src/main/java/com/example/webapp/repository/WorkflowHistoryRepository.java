package com.example.webapp.repository;

import com.example.webapp.model.Workflow;
import com.example.webapp.model.WorkflowHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowHistoryRepository extends JpaRepository<WorkflowHistory, Long> {

    List<WorkflowHistory> findByWorkflowOrderByCompletedAtDesc(Workflow workflow);

    // fallback by workflow (if you prefer by stage_date)
    List<WorkflowHistory> findByWorkflowOrderByStageDateDesc(Workflow workflow);
}
