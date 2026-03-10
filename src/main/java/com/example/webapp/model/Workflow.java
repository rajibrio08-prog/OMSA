// KEEP BACKUP of previous Workflow.java before replacing
package com.example.webapp.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "workflow")
public class Workflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to ItemTracker item.id
    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "client_name")
    private String clientName;

    @Column(name = "current_stage")
    private Integer currentStage;

    @Column(name = "status")
    private String status;

    @Column(name = "completed")
    private Boolean completed;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "updated_at")
    private LocalDate updatedAt;
}
