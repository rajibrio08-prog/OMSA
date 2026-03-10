package com.example.webapp.service;

import com.example.webapp.model.ItemTracker;
import com.example.webapp.model.ItemTrackerHistory;
import com.example.webapp.repository.ItemTrackerRepository;
import com.example.webapp.repository.ItemTrackerHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ItemTrackerService {

    @Autowired
    private ItemTrackerRepository itemTrackerRepository;

    @Autowired
    private ItemTrackerHistoryRepository historyRepository;

    @Autowired
    private WorkflowService workflowService;

    // ---------------------------
    // Get all items
    // ---------------------------
    public List<ItemTracker> getAllItemTrackers() {
        return itemTrackerRepository.findAll();
    }

    public ItemTracker getItemById(Long id) {
        return itemTrackerRepository.findById(id).orElse(null);
    }

    // ------------------------------------
    // Add new item → uses saveItemTracker()
    // ------------------------------------
    public ItemTracker addItem(ItemTracker item) {
        return saveItemTracker(item);
    }

    // -------------------------------------------------------
    // Save ItemTracker
    // Creates workflow ONLY when item is newly created
    // -------------------------------------------------------
    public ItemTracker saveItemTracker(ItemTracker itemTracker) {

        boolean isNew = (itemTracker.getId() == null);

        ItemTracker savedItem = itemTrackerRepository.save(itemTracker);

        if (isNew) {
            // Create workflow for new item (ONLY HERE)
            workflowService.createNewWorkflow(
                    savedItem.getItemName(),
                    savedItem.getItemOwner(),
                    savedItem.getId()  // link to item
            );
        }

        return savedItem;
    }


    // ---------------------------
    // Delete item
    // ---------------------------
    public void deleteItemTracker(Long id) {
        itemTrackerRepository.deleteById(id);
    }

    // ---------------------------
    // Update target date
    // ---------------------------
    public void updateTargetDate(Long id, LocalDate newTargetDate) {
        ItemTracker item = getItemById(id);
        if (item != null) {
            item.setCurrentTargetDate(newTargetDate);
            saveItemTracker(item);
        }
    }

    // ---------------------------------------------------
    // Update status → move delivered items to history
    // ---------------------------------------------------
    public void updateStatus(Long id, String status) {
        ItemTracker item = getItemById(id);
        if (item != null) {
            item.setStatus(status);

            if ("Delivered".equalsIgnoreCase(status)) {

                item.setActualDeliveryDate(LocalDate.now());

                ItemTrackerHistory history = new ItemTrackerHistory();
                history.setItemName(item.getItemName());
                history.setItemOwner(item.getItemOwner());
                history.setOrderPlaceDate(item.getOrderPlaceDate());
                history.setOriginalTargetDate(item.getOriginalTargetDate());
                history.setCurrentTargetDate(item.getCurrentTargetDate());
                history.setActualDeliveryDate(item.getActualDeliveryDate());
                history.setStatus("Delivered");

                historyRepository.save(history);

                // Remove from main tracker
                itemTrackerRepository.delete(item);

            } else {
                saveItemTracker(item);
            }
        }
    }

    // ---------------------------
    // Get history list
    // ---------------------------
    public List<ItemTrackerHistory> getAllHistoryItems() {
        return historyRepository.findAll();
    }
}
