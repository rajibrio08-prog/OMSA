package com.example.webapp.service;

import com.example.webapp.model.ItemTrackerHistory;
import com.example.webapp.repository.ItemTrackerHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ItemTrackerHistoryService {

    @Autowired
    private ItemTrackerHistoryRepository itemTrackerHistoryRepository;

    // সব history item fetch করা
    public List<ItemTrackerHistory> getAllHistory() {
        return itemTrackerHistoryRepository.findAll();
    }

    // নতুন history item save করা
    public ItemTrackerHistory saveHistory(ItemTrackerHistory historyItem) {
        return itemTrackerHistoryRepository.save(historyItem);
    }

    // Optional: যদি ID দিয়ে fetch করতে চান
    public Optional<ItemTrackerHistory> getHistoryById(Long id) {
        return itemTrackerHistoryRepository.findById(id);
    }

    // Optional: delete করার জন্য
    public void deleteHistory(Long id) {
        itemTrackerHistoryRepository.deleteById(id);
    }
}
