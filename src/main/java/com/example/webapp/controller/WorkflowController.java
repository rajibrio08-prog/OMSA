package com.example.webapp.controller;

import com.example.webapp.model.Workflow;
import com.example.webapp.model.WorkflowHistory;
import com.example.webapp.model.WorkflowStage;
import com.example.webapp.service.WorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpSession;

@Controller
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    // View workflow by item_id (used by item-tracker link)
    @GetMapping("/stage")
    public String showWorkflowStage(@RequestParam("item_id") Long itemId, Model model) {
        Workflow workflow = workflowService.getWorkflowByItemId(itemId);

        if (workflow == null) {
            model.addAttribute("error", "Workflow not found.");
            model.addAttribute("workflow", new Workflow());
            model.addAttribute("stages", List.of());
            return "workflow-stage";
        }

        List<WorkflowStage> stages = workflowService.getWorkflowStages(workflow.getId());
        model.addAttribute("workflow", workflow);
        model.addAttribute("stages", stages);
        return "workflow-stage";
    }

    @GetMapping("/workflow/stage-page")
    public String showWorkflowStagePage(@RequestParam("item_id") Long itemId, Model model) {
        return showWorkflowStage(itemId, model);
    }

    // Alternative loader by itemName+clientName (keeps old behavior)
    @GetMapping("/workflow/stage/load")
    public String loadStages(@RequestParam String itemName,
                             @RequestParam String clientName,
                             Model model) {

        Workflow wf = workflowService.getWorkflowByItemAndClient(itemName, clientName);

        if (wf == null) {
            model.addAttribute("error", "Workflow not found.");
            model.addAttribute("workflow", new Workflow());
            model.addAttribute("stages", List.of());
            return "workflow-stage";
        }

        List<WorkflowStage> stages = workflowService.getWorkflowStages(wf.getId());
        model.addAttribute("workflow", wf);
        model.addAttribute("stages", stages);
        return "workflow-stage";
    }

    @GetMapping("/workflow/stage")
    public String showWorkflowStageAlias(@RequestParam("item_id") Long itemId, Model model) {
        return showWorkflowStage(itemId, model);
    }

    // Mark done (the single action user wanted) — now accepts vendorName and transporterName
    @PostMapping("/workflow/stage/done")
    public String markStageDone(@RequestParam("stageId") Long stageId,
                                @RequestParam(name = "remarks", required = false) String remarks,
                                @RequestParam(name = "vendorName", required = false) String vendorName,
                                @RequestParam(name = "transporterName", required = false) String transporterName,
                                @RequestParam(name = "workflowId", required = false) Long workflowId,
                                HttpSession session) {

        try {
            workflowService.markStageDone(stageId, remarks, vendorName, transporterName);
        } catch (IllegalArgumentException ex) {
            String msg = URLEncoder.encode(ex.getMessage(), StandardCharsets.UTF_8);
            Long itemId = null;
            if (workflowId != null) {
                itemId = workflowService.getWorkflowById(workflowId).map(Workflow::getItemId).orElse(null);
            }
            return "redirect:/stage?item_id=" + (itemId != null ? itemId : "") + "&error=" + msg;
        }

        if (workflowId != null) {
            Long itemId = workflowService.getWorkflowById(workflowId).map(Workflow::getItemId).orElse(null);
            return "redirect:/stage?item_id=" + (itemId != null ? itemId : "");
        } else {
            return "redirect:/tracker";
        }
    }

    // Update stage (save status/remarks/date without marking complete) — now accepts vendor/transporter
    @PostMapping("/workflow/stage/update")
    public String updateStage(@RequestParam("stageId") Long stageId,
                              @RequestParam(name = "remarks", required = false) String remarks,
                              @RequestParam(name = "status", required = false) String status,
                              @RequestParam(name = "stageDate", required = false) String stageDateIso,
                              @RequestParam(name = "vendorName", required = false) String vendorName,
                              @RequestParam(name = "transporterName", required = false) String transporterName,
                              @RequestParam(name = "item_id", required = false) Long itemId) {

        LocalDate sd = null;
        if (stageDateIso != null && !stageDateIso.isBlank()) {
            sd = LocalDate.parse(stageDateIso);
        }

        try {
            workflowService.updateStage(stageId, remarks, status, sd, vendorName, transporterName);
        } catch (IllegalArgumentException ex) {
            String msg = URLEncoder.encode(ex.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/stage?item_id=" + (itemId != null ? itemId : "") + "&error=" + msg;
        }

        if (itemId != null) {
            return "redirect:/stage?item_id=" + itemId;
        }
        return "redirect:/tracker";
    }

    // Workflow history view
    @GetMapping("/workflow/history")
    public String showHistory(@RequestParam(name = "item_id", required = false) Long itemId, Model model) {
        if (itemId == null) {
            model.addAttribute("histories", List.of());
            model.addAttribute("error", "item_id missing");
            return "workflow-history";
        }
        Workflow wf = workflowService.getWorkflowByItemId(itemId);
        if (wf == null) {
            model.addAttribute("histories", List.of());
            model.addAttribute("error", "Workflow not found");
            return "workflow-history";
        }
        List<WorkflowHistory> histories = workflowService.getWorkflowHistory(wf.getId());
        model.addAttribute("histories", histories);
        model.addAttribute("workflow", wf);
        return "workflow-history";
    }
}
