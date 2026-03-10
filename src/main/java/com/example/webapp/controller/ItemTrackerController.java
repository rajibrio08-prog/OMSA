package com.example.webapp.controller;

import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.webapp.model.ItemTracker;
import com.example.webapp.model.ItemTrackerHistory;
import com.example.webapp.service.ItemTrackerHistoryService;
import com.example.webapp.service.ItemTrackerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ItemTrackerController {

    @Autowired
    private ItemTrackerService itemTrackerService;

    @Autowired
    private ItemTrackerHistoryService itemTrackerHistoryService;

    private boolean isNotLoggedIn(HttpSession session) {
        return session.getAttribute("loggedIn") == null || !(Boolean) session.getAttribute("loggedIn");
    }

    @GetMapping("/tracker")
    public String showItemTracker(HttpSession session, Model model) {

        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }

        List<ItemTracker> items = itemTrackerService.getAllItemTrackers();

        items.forEach(it -> {
            try {
                it.calculateDaysAndColor();
            } catch (Exception ex) {
                it.setDaysDelayed(0);
                it.setDaysColor("text-gray-700");
            }
        });

        model.addAttribute("trackedItems", items);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("item", new ItemTracker());

        return "item-tracker";
    }

    @PostMapping("/item/add")
    public String saveItem(@ModelAttribute ItemTracker item) {
        itemTrackerService.addItem(item);
        return "redirect:/item-tracker";
    }

    @PostMapping("/tracker/add")
    public String addItemTracker(@RequestParam("itemName") String itemName,
                                 @RequestParam("itemOwner") String itemOwner,
                                 @RequestParam("orderPlaceDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate orderPlaceDate,
                                 @RequestParam("originalTargetDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate originalTargetDate,
                                 @RequestParam(value = "itemValue", required = false) java.math.BigDecimal itemValue,
                                 @RequestParam(value = "vendorName", required = false) String vendorName,
                                 @RequestParam(value = "transporterName", required = false) String transporterName,
                                 @RequestParam(value = "currentTargetDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate currentTargetDate,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        try {

            ItemTracker newItem = new ItemTracker();
            newItem.setItemName(itemName);
            newItem.setItemOwner(itemOwner);
            newItem.setOrderPlaceDate(orderPlaceDate);
            newItem.setOriginalTargetDate(originalTargetDate);
            newItem.setCurrentTargetDate(currentTargetDate != null ? currentTargetDate : originalTargetDate);

            newItem.setStatus("Pending");

            if (itemValue != null) newItem.setItemValue(itemValue);

            // NEW FIELDS ✔
            newItem.setVendorName(vendorName);
            newItem.setTransporterName(transporterName);

            itemTrackerService.saveItemTracker(newItem);

            redirectAttributes.addFlashAttribute("success", "Item Tracker entry added successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving item tracker: " + e.getMessage());
        }

        return "redirect:/tracker";
    }

    @PostMapping("/tracker/delete")
    public String deleteItem(@RequestParam("id") Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        try {
            itemTrackerService.deleteItemTracker(id);
            redirectAttributes.addFlashAttribute("success", "Item deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting item: " + e.getMessage());
        }

        return "redirect:/tracker";
    }

    @PostMapping("/tracker/update-target")
    public String updateTargetDate(@RequestParam("id") Long id,
                                   @RequestParam("newTargetDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate newTargetDate,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        try {
            itemTrackerService.updateTargetDate(id, newTargetDate);
            redirectAttributes.addFlashAttribute("success", "Target Date updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating target date: " + e.getMessage());
        }

        return "redirect:/tracker";
    }

    @PostMapping("/tracker/update-status")
    public String updateStatus(@RequestParam("id") Long id,
                               @RequestParam("status") String status,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        try {

            ItemTracker item = itemTrackerService.getItemById(id);
            item.setStatus(status);

            if ("Delivered".equalsIgnoreCase(status)) {

                item.setActualDeliveryDate(LocalDate.now());

                ItemTrackerHistory historyItem = new ItemTrackerHistory();
                historyItem.setItemName(item.getItemName());
                historyItem.setItemOwner(item.getItemOwner());
                historyItem.setOrderPlaceDate(item.getOrderPlaceDate());
                historyItem.setOriginalTargetDate(item.getOriginalTargetDate());
                historyItem.setCurrentTargetDate(item.getCurrentTargetDate());
                historyItem.setActualDeliveryDate(item.getActualDeliveryDate());
                historyItem.setStatus("Delivered");
                historyItem.setCreatedAt(LocalDateTime.now());

                // NEW — Copy vendorName ✔
                historyItem.setVendorName(item.getVendorName());

                itemTrackerHistoryService.saveHistory(historyItem);

                itemTrackerService.deleteItemTracker(id);

            } else {
                itemTrackerService.saveItemTracker(item);
            }

            redirectAttributes.addFlashAttribute("success", "Status updated successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating status: " + e.getMessage());
        }

        return "redirect:/tracker";
    }

    @GetMapping("/tracker/history")
    public String showTrackerHistory(HttpSession session, Model model) {
        if (isNotLoggedIn(session)) return "redirect:/login";

        List<ItemTrackerHistory> deliveredItems = itemTrackerHistoryService.getAllHistory();
        model.addAttribute("historyItems", deliveredItems);

        return "item-tracker-history";
    }
}
