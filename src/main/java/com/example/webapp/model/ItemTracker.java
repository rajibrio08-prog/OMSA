package com.example.webapp.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;

@Entity
@Table(name = "item_tracker")
public class ItemTracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_value")
    private BigDecimal itemValue;

    // NEW FIELD ✔
    @Column(name = "vendor_name")
    private String vendorName;

    // NEW FIELD ✔
    @Column(name = "transporter_name")
    private String transporterName;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "item_owner")
    private String itemOwner;

    @Column(name = "original_target_date")
    private LocalDate originalTargetDate;

    @Column(name = "current_target_date")
    private LocalDate currentTargetDate;

    @Column(name = "order_place_date")
    private LocalDate orderPlaceDate;

    @Column(name = "status")
    private String status = "Pending";

    @Column(name = "actual_delivery_date")
    private LocalDate actualDeliveryDate;

    private long daysDelayed;
    private String daysColor;

    @Transient
    private String colorCode;

    public long getDaysDelayed() { return this.daysDelayed; }
    public String getDaysColor() { return this.daysColor; }

    public void setDaysColor(String daysColor) { this.daysColor = daysColor; }
    public void setDaysDelayed(long daysDelayed) { this.daysDelayed = daysDelayed; }

    public void calculateDaysAndColor() {
        if (status.equalsIgnoreCase("Delivered")) {
            daysDelayed = 0;
            daysColor = "text-green-600";
        } else if (currentTargetDate != null) {
            long diff = ChronoUnit.DAYS.between(LocalDate.now(), currentTargetDate);
            daysDelayed = -diff;
            if (diff < 0) {
                daysColor = "text-red-600";
            } else if (diff <= 3) {
                daysColor = "text-amber-600";
            } else {
                daysColor = "text-gray-700";
            }
        } else {
            daysDelayed = 0;
            daysColor = "text-gray-700";
        }
    }

    // ======================= GETTERS & SETTERS =======================

    public BigDecimal getItemValue() { return itemValue; }
    public void setItemValue(BigDecimal itemValue) { this.itemValue = itemValue; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public String getTransporterName() { return transporterName; }
    public void setTransporterName(String transporterName) { this.transporterName = transporterName; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getItemOwner() { return itemOwner; }
    public void setItemOwner(String itemOwner) { this.itemOwner = itemOwner; }

    public LocalDate getOriginalTargetDate() { return originalTargetDate; }
    public void setOriginalTargetDate(LocalDate originalTargetDate) { this.originalTargetDate = originalTargetDate; }

    public LocalDate getCurrentTargetDate() { return currentTargetDate; }
    public void setCurrentTargetDate(LocalDate currentTargetDate) { this.currentTargetDate= currentTargetDate; }

    public LocalDate getOrderPlaceDate() { return orderPlaceDate; }
    public void setOrderPlaceDate(LocalDate orderPlaceDate) { this.orderPlaceDate = orderPlaceDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getActualDeliveryDate() { return actualDeliveryDate; }
    public void setActualDeliveryDate(LocalDate actualDeliveryDate) { this.actualDeliveryDate = actualDeliveryDate; }
}
