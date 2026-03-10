package com.example.webapp.controller;

import com.example.webapp.model.ActionTask;
import com.example.webapp.model.TaskStatus;
import com.example.webapp.service.ActionTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ActionTaskController {

    @Autowired
    private ActionTaskService service;

    // Load Page
    @GetMapping("/action-tracker")
    public String viewTracker(Model model) {
        model.addAttribute("tasks", service.getAllTasks());
        model.addAttribute("statuses", TaskStatus.values());
        return "action-tracker";
    }

    // API → All tasks
    @GetMapping("/api/tasks")
    @ResponseBody
    public List<ActionTask> getAll() {
        return service.getAllTasks();
    }

    // API → Get by ID
    @GetMapping("/api/tasks/{id}")
    @ResponseBody
    public ResponseEntity<ActionTask> getOne(@PathVariable Long id) {
        return service.getTask(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // API → Save / Update
    @PostMapping("/api/tasks")
    @ResponseBody
    public ResponseEntity<ActionTask> save(@RequestBody ActionTask task) {
        return ResponseEntity.ok(service.saveTask(task));
    }

    // API → Delete
    @DeleteMapping("/api/tasks/{id}")
    @ResponseBody
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.deleteTask(id);
        return ResponseEntity.ok().build();
    }

    // API → Search
    @GetMapping("/api/tasks/search")
    @ResponseBody
    public List<ActionTask> search(@RequestParam String q) {
        return service.searchTasks(q);
    }

    // API → Filter by status
    @GetMapping("/api/tasks/filter")
    @ResponseBody
    public List<ActionTask> filter(@RequestParam String status) {
        if (status.equalsIgnoreCase("ALL")) {
            return service.getAllTasks();
        }
        return service.filterByStatus(TaskStatus.valueOf(status));
    }
}
