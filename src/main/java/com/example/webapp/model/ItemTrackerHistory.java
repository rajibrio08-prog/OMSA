package com.example.webapp.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "item_tracker_history")
public class ItemTrackerHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "vendor_name")
    private String vendorName;

    @Column(name = "item_owner")
    private String itemOwner;

    @Column(name = "order_place_date")
    private LocalDate orderPlaceDate;

    @Column(name = "original_target_date")
    private LocalDate originalTargetDate;

    @Column(name = "current_target_date")
    private LocalDate currentTargetDate;

    @Column(name = "actual_delivery_date")
    private LocalDate actualDeliveryDate;

    @Column(name = "status")
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public String getItemOwner() { return itemOwner; }
    public void setItemOwner(String itemOwner) { this.itemOwner = itemOwner; }

    public LocalDate getOrderPlaceDate() { return orderPlaceDate; }
    public void setOrderPlaceDate(LocalDate orderPlaceDate) { this.orderPlaceDate = orderPlaceDate; }

    public LocalDate getOriginalTargetDate() { return originalTargetDate; }
    public void setOriginalTargetDate(LocalDate originalTargetDate) { this.originalTargetDate = originalTargetDate; }

    public LocalDate getCurrentTargetDate() { return currentTargetDate; }
    public void setCurrentTargetDate(LocalDate currentTargetDate) { this.currentTargetDate = currentTargetDate; }

    public LocalDate getActualDeliveryDate() { return actualDeliveryDate; }
    public void setActualDeliveryDate(LocalDate actualDeliveryDate) { this.actualDeliveryDate = actualDeliveryDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
