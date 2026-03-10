// KEEP BACKUP of previous WorkflowHistory.java before replacing
package com.example.webapp.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "workflow_history")
public class WorkflowHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Keep link to workflow
    @ManyToOne
    @JoinColumn(name = "workflow_id")
    private Workflow workflow;

    // optional: keep itemId snapshot (helps queries)
    @Column(name = "item_id")
    private Long itemId;

    @Column(name = "stage_name")
    private String stageName;

    @Column(name = "stage_date")
    private LocalDate stageDate;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "snapshot", columnDefinition = "text")
    private String snapshot; // optional JSON snapshot
}
