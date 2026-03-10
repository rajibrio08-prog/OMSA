package com.example.webapp.repository;

import com.example.webapp.model.Workflow;
import com.example.webapp.model.WorkflowStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowStageRepository extends JpaRepository<WorkflowStage, Long> {
    List<WorkflowStage> findByWorkflowOrderByStageNumberAsc(Workflow workflow);

    // new helper
    WorkflowStage findByWorkflowAndStageNumber(Workflow workflow, Integer stageNumber);
}
