package com.example.webapp.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "workflow_stage")
public class WorkflowStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // owning workflow
    @ManyToOne
    @JoinColumn(name = "workflow_id")
    private Workflow workflow;

    @Column(name = "stage_number")
    private Integer stageNumber;

    @Column(name = "stage_name")
    private String stageName;

    @Column(name = "stage_date")
    private LocalDate stageDate;

    @Column(name = "status")
    private String status; // e.g., NOT_STARTED, STARTED, IN_PROGRESS, DELIVERED

    @Column(name = "vendor_name")
    private String vendorName;

    @Column(name = "transporter_name")
    private String transporterName;

    @Column(name = "remarks", columnDefinition = "text")
    private String remarks;

    @Column(name = "completed")
    private Boolean completed;
}
