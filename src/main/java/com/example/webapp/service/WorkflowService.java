package com.example.webapp.service;

import com.example.webapp.model.Workflow;
import com.example.webapp.model.WorkflowHistory;
import com.example.webapp.model.WorkflowStage;
import com.example.webapp.repository.WorkflowHistoryRepository;
import com.example.webapp.repository.WorkflowRepository;
import com.example.webapp.repository.WorkflowStageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final WorkflowStageRepository workflowStageRepository;
    private final WorkflowHistoryRepository workflowHistoryRepository;

    public WorkflowService(WorkflowRepository workflowRepository,
                           WorkflowStageRepository workflowStageRepository,
                           WorkflowHistoryRepository workflowHistoryRepository) {
        this.workflowRepository = workflowRepository;
        this.workflowStageRepository = workflowStageRepository;
        this.workflowHistoryRepository = workflowHistoryRepository;
    }

    // Create workflow + default stages
    @Transactional
    public Workflow createWorkflow(Workflow workflow) {
        workflow.setCreatedAt(LocalDate.now());
        workflow.setUpdatedAt(LocalDate.now());
        workflow.setCompleted(false);
        workflow.setCurrentStage(1);
        workflow.setStatus("IN_PROGRESS");

        Workflow saved = workflowRepository.save(workflow);

        // default set of stages (same for every item)
        List<String> stageNames = Arrays.asList(
                "Order Placement",
                "Procurement from Vendor",
                "Transport to Local Warehouse",
                "Package Loading & Unloading",
                "Transport to Border",
                "Final Export & Delivery"
        );

        int num = 1;
        for (String name : stageNames) {
            WorkflowStage s = new WorkflowStage();
            s.setWorkflow(saved);
            s.setStageNumber(num++);
            s.setStageName(name);
            s.setCompleted(false);
            s.setStatus("NOT_STARTED");
            workflowStageRepository.save(s);
        }

        return saved;
    }

    // convenience: create from item details
    public Workflow createNewWorkflow(String itemName, String clientName, Long itemId) {
        Workflow wf = new Workflow();
        wf.setItemName(itemName);
        wf.setClientName(clientName);
        wf.setItemId(itemId);
        return createWorkflow(wf);
    }

    public Optional<Workflow> getWorkflowById(Long id) {
        return workflowRepository.findById(id);
    }

    public Workflow getWorkflowByItemId(Long itemId) {
        return workflowRepository.findByItemId(itemId);
    }

    public Workflow getWorkflowByItemAndClient(String itemName, String clientName) {
        return workflowRepository.findByItemNameAndClientName(itemName, clientName);
    }

    public List<WorkflowStage> getWorkflowStages(Long workflowId) {
        Workflow wf = workflowRepository.findById(workflowId).orElseThrow();
        return workflowStageRepository.findByWorkflowOrderByStageNumberAsc(wf);
    }

    public List<WorkflowHistory> getWorkflowHistory(Long workflowId) {
        Workflow wf = workflowRepository.findById(workflowId).orElseThrow();
        return workflowHistoryRepository.findByWorkflowOrderByCompletedAtDesc(wf);
    }

    // Mark a specific stage done and create history entry
    @Transactional
    public void markStageDone(Long stageId, String remarks, String vendorName, String transporterName) {
        WorkflowStage stage = workflowStageRepository.findById(stageId).orElseThrow();
        stage.setCompleted(true);
        stage.setStageDate(LocalDate.now());
        stage.setRemarks(remarks);
        stage.setStatus("DELIVERED");

        // enforce required fields for specific stages (required per your request)
        if (stage.getStageNumber() != null && stage.getStageNumber() == 1) {
            if (vendorName == null || vendorName.isBlank()) {
                throw new IllegalArgumentException("Vendor name is required for Order Placement stage");
            }
            stage.setVendorName(vendorName);
        }
        if (stage.getStageNumber() != null && stage.getStageNumber() == 3) {
            if (transporterName == null || transporterName.isBlank()) {
                throw new IllegalArgumentException("Transporter name is required for Transport stage");
            }
            stage.setTransporterName(transporterName);
        }

        workflowStageRepository.save(stage);

        Workflow wf = stage.getWorkflow();

        WorkflowHistory history = new WorkflowHistory();
        history.setWorkflow(wf);
        history.setItemId(wf.getItemId());
        history.setStageName(stage.getStageName());
        history.setStageDate(stage.getStageDate());
        history.setRemarks(remarks);
        history.setCompletedAt(LocalDateTime.now());
        workflowHistoryRepository.save(history);

        // set wf.currentStage to next stage number if exists
        int next = stage.getStageNumber() + 1;
        List<WorkflowStage> all = workflowStageRepository.findByWorkflowOrderByStageNumberAsc(wf);
        if (next > all.size()) {
            wf.setCompleted(true);
            wf.setStatus("COMPLETED");
        } else {
            wf.setCurrentStage(next);
        }
        wf.setUpdatedAt(LocalDate.now());
        workflowRepository.save(wf);
    }

    // Update stage fields (save progress without marking complete)
    @Transactional
    public void updateStage(Long stageId, String remarks, String status, LocalDate stageDate, String vendorName, String transporterName) {
        WorkflowStage stage = workflowStageRepository.findById(stageId).orElseThrow();
        stage.setRemarks(remarks);
        stage.setStatus(status);
        if (stageDate != null) stage.setStageDate(stageDate);

        // enforce required fields if provided for specific stages (server-side)
        if (stage.getStageNumber() != null && stage.getStageNumber() == 1) {
            // If update is trying to set vendorName (or leave it null when required on your flow),
            // we require non-null vendor for stage 1 as per your requirement
            if (vendorName == null || vendorName.isBlank()) {
                throw new IllegalArgumentException("Vendor name is required for Order Placement stage");
            }
            stage.setVendorName(vendorName);
        }
        if (stage.getStageNumber() != null && stage.getStageNumber() == 3) {
            if (transporterName == null || transporterName.isBlank()) {
                throw new IllegalArgumentException("Transporter name is required for Transport stage");
            }
            stage.setTransporterName(transporterName);
        }

        workflowStageRepository.save(stage);
    }

    /**
     * Helper to fetch vendor name for an item (from stage 1)
     */
    public String getVendorNameForItem(Long itemId) {
        Workflow wf = getWorkflowByItemId(itemId);
        if (wf == null) return null;
        WorkflowStage stage1 = workflowStageRepository.findByWorkflowAndStageNumber(wf, 1);
        return stage1 != null ? stage1.getVendorName() : null;
    }

    // other existing methods left untouched...
}
