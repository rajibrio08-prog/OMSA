package com.example.webapp.repository;

import com.example.webapp.model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    Workflow findByItemNameAndClientName(String itemName, String clientName);

    Workflow findByItemId(Long itemId);
}
