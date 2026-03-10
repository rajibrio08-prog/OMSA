package com.example.webapp.service;

import com.example.webapp.model.ActionTask;
import com.example.webapp.model.TaskStatus;
import com.example.webapp.repository.ActionTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ActionTaskService {

    @Autowired
    private ActionTaskRepository repo;

    public List<ActionTask> getAllTasks() {
        return repo.findAll();
    }

    public Optional<ActionTask> getTask(Long id) {
        return repo.findById(id);
    }

    public ActionTask saveTask(ActionTask task) {
        return repo.save(task);
    }

    public void deleteTask(Long id) {
        repo.deleteById(id);
    }

    public List<ActionTask> filterByStatus(TaskStatus status) {
        return repo.findByStatus(status);
    }

    public List<ActionTask> searchTasks(String q) {
        List<ActionTask> byName = repo.findByTaskNameContainingIgnoreCase(q);
        List<ActionTask> byAssign = repo.findByAssignToContainingIgnoreCase(q);
        byName.addAll(byAssign);
        return byName;
    }
}
